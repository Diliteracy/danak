"use strict";
var __createBinding = (this && this.__createBinding) || (Object.create ? (function(o, m, k, k2) {
    if (k2 === undefined) k2 = k;
    Object.defineProperty(o, k2, { enumerable: true, get: function() { return m[k]; } });
}) : (function(o, m, k, k2) {
    if (k2 === undefined) k2 = k;
    o[k2] = m[k];
}));
var __setModuleDefault = (this && this.__setModuleDefault) || (Object.create ? (function(o, v) {
    Object.defineProperty(o, "default", { enumerable: true, value: v });
}) : function(o, v) {
    o["default"] = v;
});
var __importStar = (this && this.__importStar) || function (mod) {
    if (mod && mod.__esModule) return mod;
    var result = {};
    if (mod != null) for (var k in mod) if (k !== "default" && Object.prototype.hasOwnProperty.call(mod, k)) __createBinding(result, mod, k);
    __setModuleDefault(result, mod);
    return result;
};
var __awaiter = (this && this.__awaiter) || function (thisArg, _arguments, P, generator) {
    function adopt(value) { return value instanceof P ? value : new P(function (resolve) { resolve(value); }); }
    return new (P || (P = Promise))(function (resolve, reject) {
        function fulfilled(value) { try { step(generator.next(value)); } catch (e) { reject(e); } }
        function rejected(value) { try { step(generator["throw"](value)); } catch (e) { reject(e); } }
        function step(result) { result.done ? resolve(result.value) : adopt(result.value).then(fulfilled, rejected); }
        step((generator = generator.apply(thisArg, _arguments || [])).next());
    });
};
Object.defineProperty(exports, "__esModule", { value: true });
exports.FileSystemEntry = exports.IO = void 0;
const fs = __importStar(require("fs"));
const glob = __importStar(require("glob"));
const path = __importStar(require("path"));
const crypto = __importStar(require("crypto"));
class IO {
    static hashFile(filePath, hashName = 'md5') {
        return __awaiter(this, void 0, void 0, function* () {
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
            });
        });
    }
    static compareFiles(filePath1, filePath2) {
        return __awaiter(this, void 0, void 0, function* () {
            // check size
            const s1 = fs.statSync(filePath1).size;
            const s2 = fs.statSync(filePath2).size;
            if (s1 !== s2) {
                return false;
            }
            // check hash
            const h1 = yield IO.hashFile(filePath1);
            const h2 = yield IO.hashFile(filePath2);
            return h1 === h2;
        });
    }
    static openWrite(filePath) {
        return fs.createWriteStream(filePath, { flags: 'w', encoding: 'utf8' });
    }
    static writeFile(filePath, content) {
        fs.writeFileSync(filePath, content, 'utf8');
    }
    static readFile(filePath) {
        return fs.readFileSync(filePath, 'utf8');
    }
    static fileExists(filePath) {
        return fs.existsSync(filePath);
    }
    static deleteFile(filePath) {
        fs.unlinkSync(filePath);
    }
    static getDirectories(dir) {
        return fs.readdirSync(dir, { withFileTypes: true })
            .filter(a => !a.isFile() && a.isDirectory())
            .map(a => a.name);
    }
    static getFiles(dir, pattern) {
        return fs.readdirSync(dir, { withFileTypes: true, })
            .filter(a => a.isFile() && !a.isDirectory())
            .map(a => a.name);
    }
    static walk(dir, pattern = "**") {
        const basePath = dir.replace(new RegExp('\\\\', 'g'), '/');
        return glob
            .sync(pattern, {
            cwd: dir
        })
            .map(relativePath => FileSystemEntry.create(basePath, relativePath));
    }
    static mkdir(dir) {
        fs.mkdirSync(dir, { recursive: true });
    }
    static rmdir(dir) {
        fs.rmdirSync(dir, { recursive: true });
    }
    static getFileSizeMB(filePath) {
        return fs.statSync(filePath).size / 1000000.0;
    }
}
exports.IO = IO;
class FileSystemEntry {
    static create(basePath, relativePath) {
        const res = new FileSystemEntry();
        res.basePath = basePath;
        res.relativePath = relativePath;
        res.fullPath = path.resolve(basePath, relativePath);
        res.isDirectory = fs.lstatSync(res.fullPath).isDirectory();
        return res;
    }
}
exports.FileSystemEntry = FileSystemEntry;
//# sourceMappingURL=io.js.map