import { Diff } from './types';
import { ObjectHelper } from './util/object-helper';
import { IO, FileSystemEntry } from './util/io';
import { Logger } from './logging/logger';
import * as _ from 'lodash';
import * as path from 'path'

type ContentFolder = {
    rootDir: string,
    name: string,
    version: number,
    entries: FileSystemEntry[],
    files: {}
}

function isContentFolder(folderName: string): boolean {
    const idx = folderName.indexOf('-');
    if (idx < 0) {
        return false;
    }
    const x = folderName.split('-');
    if (x.length !== 2) {
        return false;
    }
    return x[0] === 'content' && Number(x[1]) !== NaN;
}

function getHashFromFile(rootDir: string, version: number, files: object): object {
    const hashFilePath = path.resolve(rootDir, `hash-${version}.json`);
    if (!IO.fileExists(hashFilePath)) {
        return null;
    }
    let hash: object = null;
    try {
        const hashString = IO.readFile(hashFilePath);
        hash = JSON.parse(hashString);
    } catch (error) {
        Logger.error('ERR', error);
        IO.deleteFile(hashFilePath);
        IO.deleteFile(path.resolve(rootDir, `list-${version}.json`));
    }

    if (!_.isNil(hash)) {
        // check hash with files
        const diff = ObjectHelper.diff(files, hash);
        if (diff.keysInSrcNotInDst.length > 0) {
            Logger.error('ERR', `There files are not hashed for ${version}!\n${diff.keysInSrcNotInDst.join('\n')}`)
            hash = null;
        } else if (diff.keysInDstNotInSrc.length > 0) {
            Logger.error('ERR', `These files are hashed but do not exist for ${version}!\n${diff.keysInDstNotInSrc.join('\n')}`)
            hash = null;
        }
    }

    return hash;
}

async function generateHash(contentFolder: ContentFolder): Promise<void> {
    const files = Object.keys(contentFolder.files);
    for (let i = 0; i < files.length; i++) {
        const file = files[i];
        const hash = await IO.hashFile(path.resolve(contentFolder.rootDir, contentFolder.name, file), 'md5');
        contentFolder.files[file] = hash;
    }
}

async function storeHash(contentFolder: ContentFolder): Promise<void> {
    const filePath = path.resolve(contentFolder.rootDir, `hash-${contentFolder.version}.json`);
    IO.writeFile(filePath, JSON.stringify(contentFolder.files, null, 2));
    const listFilePath = path.resolve(contentFolder.rootDir, `list-${contentFolder.version}.json`);
    IO.writeFile(listFilePath, JSON.stringify({
        files: Object.keys(contentFolder.files)
    }, null, 2));
}

async function loadContentFolder(rootDir: string, folderName: string, overwriteHash: boolean): Promise<ContentFolder> {
    const version = Number(folderName.split('-')[1])
    const entries = IO.walk(path.resolve(rootDir, folderName), "**");
    const files = {};
    entries
        // only files
        .filter(e => !e.isDirectory)
        .forEach(e => {
            files[e.relativePath] = '---';
        });
    const x: ContentFolder = {
        rootDir: rootDir,
        name: folderName,
        version: version,
        entries: entries,
        files: files
    };

    // load hash file
    const hash = getHashFromFile(rootDir, version, files);

    if (!_.isNil(hash) && !overwriteHash) {
        // reuse hash
        x.files = hash;
    } else {
        // generate & store hash
        Logger.log('INF', `Now will create hash for ${version}`)
        await generateHash(x);
        await storeHash(x);
    }

    return x;
}

function generateDiff(from: ContentFolder, to: ContentFolder): Diff {
    const res: Diff = {
        from: from.version,
        to: to.version,
        deleted: [],
        added: [],
        updated: []
    };

    const diff = ObjectHelper.diff(from.files, to.files);
    if (diff.keysInDstNotInSrc.length > 0) {
        diff.keysInDstNotInSrc.forEach(a => res.added.push(a))
    }
    if (diff.keysInSrcNotInDst.length > 0) {
        diff.keysInSrcNotInDst.forEach(a => res.deleted.push(a))
    }
    if (diff.keysIntersection.length > 0) {
        diff.keysIntersection.forEach(a => {
            if (from.files[a] !== to.files[a]) {
                res.updated.push(a);
            }
        })
    }

    return res;
}

async function storeDiff(rootDir: string, from: ContentFolder, to: ContentFolder, overwriteDiff: boolean): Promise<void> {
    const name = `diff-${from.version}-${to.version}.json`;
    const filePath = path.resolve(rootDir, name)
    if (!IO.fileExists(filePath) || overwriteDiff) {
        Logger.log('INF', `Storing ${name}`);
        const diff = generateDiff(from, to);
        IO.writeFile(filePath, JSON.stringify(diff, null, 2));
    }
}

export async function loadContentFolders(rootDir: string, overwriteHash: boolean): Promise<ContentFolder[]> {
    const res: ContentFolder[] = [];
    const contentFolders = IO.getDirectories(rootDir).filter(isContentFolder);
    for (let i = 0; i < contentFolders.length; i++) {
        const cf = contentFolders[i];
        const x = await loadContentFolder(rootDir, cf, overwriteHash);
        res.push(x);
    }
    res.sort((a, b) => a.version - b.version)
    return res;
}

export async function storeAllDiffs(rootDir: string, contentFolders: ContentFolder[], overwriteDiff: boolean): Promise<void> {
    for (let i = 0; i < contentFolders.length; i++) {
        const cf = contentFolders[i];
        for (let j = i + 1; j < contentFolders.length; j++) {
            const cf2 = contentFolders[j];
            await storeDiff(rootDir, cf, cf2, overwriteDiff);
        }
    }
}

export async function storeDiffsFor(rootDir: string, contentFolders: ContentFolder[], cf: ContentFolder, overwriteDiff: boolean): Promise<void> {
    for (let i = 0; i < contentFolders.length; i++) {
        const cf2 = contentFolders[i];
        if (cf.version > cf2.version) {
            await storeDiff(rootDir, cf2, cf, overwriteDiff);
        } else if (cf.version < cf2.version) {
            await storeDiff(rootDir, cf, cf2, overwriteDiff);
        }
    }
}