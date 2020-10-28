import { Diff } from './types';
import { ObjectHelper } from './util/object-helper';
import { IO, FileSystemEntry } from './util/io';
import { Logger } from './logging/logger';
import * as _ from 'lodash';
import * as path from 'path'
import * as fs from 'fs';
import JSZip = require('jszip');


type GeneratedBatch = {
    version: number,
    files: string[],
    totalSize: number
}

type BatchManifest = {
    files: string[]
    zip: string,
    json: string
}

type ListManifest = {
    version: number
    batches: BatchManifest[]
}

type DiffManifest = {
    from: number
    to: number
    removedFiles: string[]
    batches: BatchManifest[]
}

function getListFileVersion(filePath: string): number {
    try {
        return Number(path.basename(filePath).split('.')[0].split('-')[1]);
    } catch (error) {
        return NaN;
    }
}

function getListFiles(rootDir: string): FileSystemEntry[] {
    return IO.walk(rootDir, "list-*.json");
}

function readListFile(filePath: string): string[] {
    const str = IO.readFile(filePath);
    const o = JSON.parse(str);
    return o.files;
}

function getDiffFiles(rootDir: string): FileSystemEntry[] {
    return IO.walk(rootDir, "diff-*-*.json")
}

function readDiffFile(filePath: string): Diff {
    const str = IO.readFile(filePath);
    const o = JSON.parse(str);
    return o;
}

function extractDiffFiles(diff: Diff): string[] {
    const res: string[] = [];
    diff.added.forEach(a => {
        res.push(a);
    });
    diff.updated.forEach(a => res.push(a));
    return res;
}

function generateBatch(rootDir: string, version: number, files: string[], batchMaxSizeMB: number): GeneratedBatch {
    const res: GeneratedBatch = {
        version: version,
        files: [],
        totalSize: 0
    };

    // partition files
    while (true) {
        if (files.length === 0) {
            break;
        }
        if (res.totalSize >= batchMaxSizeMB) {
            break;
        }
        const peek = files[files.length - 1];
        const size = IO.getFileSizeMB(path.resolve(rootDir, `content-${version}`, peek));
        if (res.totalSize + size <= batchMaxSizeMB) {
            res.files.push(files.pop());
            res.totalSize += size;
        } else if (res.files.length === 0) {
            res.files.push(files.pop());
            res.totalSize += size;
            break;
        } else {
            break;
        }
    }
    return res;
}

function generateBatches(rootDir: string, version: number, files: string[], batchMaxSizeMB: number): GeneratedBatch[] {
    const res: GeneratedBatch[] = [];
    while (files.length > 0) {
        const batch = generateBatch(rootDir, version, files, batchMaxSizeMB);
        if (batch.files.length > 0) {
            res.push(batch);
        }
    }
    return res;
}

function getListManifests(rootDir: string, batchMaxSizeMB: number = 100): ListManifest[] {
    const res: ListManifest[] = [];
    const listFiles = getListFiles(rootDir);
    for (let i = 0; i < listFiles.length; i++) {
        const listFile = listFiles[i];
        const files = readListFile(listFile.fullPath);
        const version = getListFileVersion(listFile.relativePath);
        const generatedBatches = generateBatches(rootDir, version, files, batchMaxSizeMB);
        const manifest: ListManifest = {
            version: version,
            batches: generatedBatches.map((a, index) => {
                return {
                    zip: `batch-${version}/${index}.zip`,
                    json: `batch-${version}/${index}.json`,
                    files: a.files
                }
            })
        }
        res.push(manifest);
    }
    return res;
}

function getDiffManifests(rootDir: string, batchMaxSizeMB: number = 100): DiffManifest[] {
    const res: DiffManifest[] = [];
    const diffFiles = getDiffFiles(rootDir);
    for (let i = 0; i < diffFiles.length; i++) {
        const diffFile = diffFiles[i];
        const diff = readDiffFile(diffFile.fullPath);
        const files = extractDiffFiles(diff);
        const generatedBatches = generateBatches(rootDir, diff.to, files, batchMaxSizeMB);
        const manifest: DiffManifest = {
            from: diff.from,
            to: diff.to,
            removedFiles: diff.deleted,
            batches: generatedBatches.map((a, index) => {
                return {
                    zip: `batch-${diff.from}-${diff.to}/${index}.zip`,
                    json: `batch-${diff.from}-${diff.to}/${index}.json`,
                    files: a.files
                }
            })
        }
        res.push(manifest);
    }
    return res;
}

async function storeZip(rootDir: string, version: number, files: string[], outputFilePath: string): Promise<void> {
    return new Promise((resolve, reject) => {
        const zip = new JSZip();
        files.forEach(file => {
            const filePath = path.resolve(rootDir, `content-${version}`, file);
            const stream = fs.createReadStream(filePath)
            zip.file(file, stream)
        });
        zip
            .generateNodeStream({
                type: 'nodebuffer',
                // if you set to true, then in ZipUtil in java you'll face this exception:
                // only deflated entries can have ext descriptor
                streamFiles: false
            })
            .pipe(fs.createWriteStream(outputFilePath))
            .on('finish', () => {
                resolve();
            })
            .on('error', err => {
                reject(`Error creating zip for: ${version}\n${err}`)
            })
    })
}

async function storeListManifest(rootDir: string, manifest: ListManifest): Promise<void> {
    const dir = path.resolve(rootDir, `batch-${manifest.version}`);
    IO.rmdir(dir);
    IO.mkdir(dir);

    // store manifest.json
    IO.writeFile(path.resolve(dir, 'manifest.json'), JSON.stringify({
        version: manifest.version,
        batches: manifest.batches.map(a => {
            return {
                json: a.json,
                zip: a.zip
            }
        })
    }, null, 2));

    // store batches (json and zip)
    for (let i = 0; i < manifest.batches.length; i++) {
        const b = manifest.batches[i];

        // json
        IO.writeFile(path.resolve(rootDir, b.json), JSON.stringify(b.files, null, 2));

        // zip
        await storeZip(rootDir, manifest.version, b.files, path.resolve(rootDir, b.zip));
    }
}

async function storeDiffManifest(rootDir: string, manifest: DiffManifest): Promise<void> {
    const dir = path.resolve(rootDir, `batch-${manifest.from}-${manifest.to}`)
    IO.rmdir(dir);
    IO.mkdir(dir)

    // store manifest.json
    IO.writeFile(path.resolve(dir, 'manifest.json'), JSON.stringify({
        from: manifest.from,
        to: manifest.to,
        removedFiles: manifest.removedFiles,
        batches: manifest.batches.map(a => {
            return {
                json: a.json,
                zip: a.zip
            }
        })
    }, null, 2));

    // store batches (json and zip)
    for (let i = 0; i < manifest.batches.length; i++) {
        const b = manifest.batches[i];

        // json
        IO.writeFile(path.resolve(rootDir, b.json), JSON.stringify(b.files, null, 2));

        // zip
        await storeZip(rootDir, manifest.to, b.files, path.resolve(rootDir, b.zip))
    }
}

export async function generateAndStoreBatchFiles(rootDir: string, batchMaxSizeMB: number) {

    const listManifests = getListManifests(rootDir, batchMaxSizeMB);
    for (let i = 0; i < listManifests.length; i++) {
        const m = listManifests[i];
        await storeListManifest(rootDir, m);
    }

    const diffManifests = getDiffManifests(rootDir, batchMaxSizeMB);
    for (let i = 0; i < diffManifests.length; i++) {
        const m = diffManifests[i];
        await storeDiffManifest(rootDir, m);
    }
}

export async function generateAndStoreBatchFilesForVersion(rootDir: string, batchMaxSizeMB: number, version: number): Promise<void> {

    const listManifests = getListManifests(rootDir, batchMaxSizeMB);
    for (let i = 0; i < listManifests.length; i++) {
        const m = listManifests[i];
        if (m.version === version) {
            await storeListManifest(rootDir, m);
        }
    }

    const diffManifests = getDiffManifests(rootDir, batchMaxSizeMB);
    for (let i = 0; i < diffManifests.length; i++) {
        const m = diffManifests[i];
        if (m.to === version || m.from === version) {
            await storeDiffManifest(rootDir, m);
        }
    }
}