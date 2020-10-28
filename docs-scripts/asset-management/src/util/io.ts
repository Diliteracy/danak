import * as _ from 'lodash';
import * as fs from 'fs';
import * as glob from 'glob';
import * as path from 'path';
import * as crypto from 'crypto';

export class IO {

    static async hashFile(filePath: string, hashName: string = 'md5'): Promise<string> {
        return new Promise((resolve, reject) => {
            const hash = crypto.createHash(hashName);
            hash.setEncoding('hex');
            const stream = fs.createReadStream(filePath);
            stream.on('error', err => reject(err));
            stream.on('end', () => {
                hash.end(() => {
                    resolve(hash.read());
                });
            });
            stream.pipe(hash, {
                end: true
            });
        })
    }

    static async compareFiles(filePath1: string, filePath2: string): Promise<boolean> {
        // check size
        const s1 = fs.statSync(filePath1).size;
        const s2 = fs.statSync(filePath2).size;
        if (s1 !== s2) {
            return false;
        }
        // check hash
        const h1 = await IO.hashFile(filePath1);
        const h2 = await IO.hashFile(filePath2);
        return h1 === h2;
    }

    static openWrite(filePath: string): fs.WriteStream {
        return fs.createWriteStream(filePath, { flags: 'w', encoding: 'utf8' });
    }

    static writeFile(filePath: string, content: string): void {
        fs.writeFileSync(filePath, content, 'utf8');
    }

    static readFile(filePath: string): string {
        return fs.readFileSync(filePath, 'utf8');
    }

    static fileExists(filePath: string): boolean {
        return fs.existsSync(filePath);
    }

    static deleteFile(filePath: string): void {
        fs.unlinkSync(filePath);
    }

    static getDirectories(dir: string): string[] {
        return fs.readdirSync(dir, { withFileTypes: true })
            .filter(a => !a.isFile() && a.isDirectory())
            .map(a => a.name);
    }

    static getFiles(dir: string, pattern: string): string[] {
        return fs.readdirSync(dir, { withFileTypes: true, })
            .filter(a => a.isFile() && !a.isDirectory())
            .map(a => a.name);
    }

    static walk(dir: string, pattern: string = "**"): FileSystemEntry[] {
        const basePath = dir.replace(new RegExp('\\\\', 'g'), '/');
        return glob
            .sync(pattern, {
                cwd: dir
            })
            .map(relativePath => FileSystemEntry.create(basePath, relativePath));
    }

    static mkdir(dir: string): void {
        fs.mkdirSync(dir, { recursive: true });
    }

    static rmdir(dir: string): void {
        fs.rmdirSync(dir, { recursive: true });
    }

    static getFileSizeMB(filePath: string): number {
        return fs.statSync(filePath).size / 1000000.0;
    }
}

export class FileSystemEntry {
    basePath: string;
    relativePath: string;
    fullPath: string;
    isDirectory: boolean;

    static create(basePath: string, relativePath: string): FileSystemEntry {
        const res = new FileSystemEntry();
        res.basePath = basePath;
        res.relativePath = relativePath;
        res.fullPath = path.resolve(basePath, relativePath);
        res.isDirectory = fs.lstatSync(res.fullPath).isDirectory();
        return res;
    }
}