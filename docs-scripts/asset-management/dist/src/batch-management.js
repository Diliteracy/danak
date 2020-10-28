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
exports.generateAndStoreBatchFilesForVersion = exports.generateAndStoreBatchFiles = void 0;
const io_1 = require("./util/io");
const path = __importStar(require("path"));
const fs = __importStar(require("fs"));
const JSZip = require("jszip");
function getListFileVersion(filePath) {
    try {
        return Number(path.basename(filePath).split('.')[0].split('-')[1]);
    }
    catch (error) {
        return NaN;
    }
}
function getListFiles(rootDir) {
    return io_1.IO.walk(rootDir, "list-*.json");
}
function readListFile(filePath) {
    const str = io_1.IO.readFile(filePath);
    const o = JSON.parse(str);
    return o.files;
}
function getDiffFiles(rootDir) {
    return io_1.IO.walk(rootDir, "diff-*-*.json");
}
function readDiffFile(filePath) {
    const str = io_1.IO.readFile(filePath);
    const o = JSON.parse(str);
    return o;
}
function extractDiffFiles(diff) {
    const res = [];
    diff.added.forEach(a => {
        res.push(a);
    });
    diff.updated.forEach(a => res.push(a));
    return res;
}
function generateBatch(rootDir, version, files, batchMaxSizeMB) {
    const res = {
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
        const size = io_1.IO.getFileSizeMB(path.resolve(rootDir, `content-${version}`, peek));
        if (res.totalSize + size <= batchMaxSizeMB) {
            res.files.push(files.pop());
            res.totalSize += size;
        }
        else if (res.files.length === 0) {
            res.files.push(files.pop());
            res.totalSize += size;
            break;
        }
        else {
            break;
        }
    }
    return res;
}
function generateBatches(rootDir, version, files, batchMaxSizeMB) {
    const res = [];
    while (files.length > 0) {
        const batch = generateBatch(rootDir, version, files, batchMaxSizeMB);
        if (batch.files.length > 0) {
            res.push(batch);
        }
    }
    return res;
}
function getListManifests(rootDir, batchMaxSizeMB = 100) {
    const res = [];
    const listFiles = getListFiles(rootDir);
    for (let i = 0; i < listFiles.length; i++) {
        const listFile = listFiles[i];
        const files = readListFile(listFile.fullPath);
        const version = getListFileVersion(listFile.relativePath);
        const generatedBatches = generateBatches(rootDir, version, files, batchMaxSizeMB);
        const manifest = {
            version: version,
            batches: generatedBatches.map((a, index) => {
                return {
                    zip: `batch-${version}/${index}.zip`,
                    json: `batch-${version}/${index}.json`,
                    files: a.files
                };
            })
        };
        res.push(manifest);
    }
    return res;
}
function getDiffManifests(rootDir, batchMaxSizeMB = 100) {
    const res = [];
    const diffFiles = getDiffFiles(rootDir);
    for (let i = 0; i < diffFiles.length; i++) {
        const diffFile = diffFiles[i];
        const diff = readDiffFile(diffFile.fullPath);
        const files = extractDiffFiles(diff);
        const generatedBatches = generateBatches(rootDir, diff.to, files, batchMaxSizeMB);
        const manifest = {
            from: diff.from,
            to: diff.to,
            removedFiles: diff.deleted,
            batches: generatedBatches.map((a, index) => {
                return {
                    zip: `batch-${diff.from}-${diff.to}/${index}.zip`,
                    json: `batch-${diff.from}-${diff.to}/${index}.json`,
                    files: a.files
                };
            })
        };
        res.push(manifest);
    }
    return res;
}
function storeZip(rootDir, version, files, outputFilePath) {
    return __awaiter(this, void 0, void 0, function* () {
        return new Promise((resolve, reject) => {
            const zip = new JSZip();
            files.forEach(file => {
                const filePath = path.resolve(rootDir, `content-${version}`, file);
                const stream = fs.createReadStream(filePath);
                zip.file(file, stream);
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
                reject(`Error creating zip for: ${version}\n${err}`);
            });
        });
    });
}
function storeListManifest(rootDir, manifest) {
    return __awaiter(this, void 0, void 0, function* () {
        const dir = path.resolve(rootDir, `batch-${manifest.version}`);
        io_1.IO.rmdir(dir);
        io_1.IO.mkdir(dir);
        // store manifest.json
        io_1.IO.writeFile(path.resolve(dir, 'manifest.json'), JSON.stringify({
            version: manifest.version,
            batches: manifest.batches.map(a => {
                return {
                    json: a.json,
                    zip: a.zip
                };
            })
        }, null, 2));
        // store batches (json and zip)
        for (let i = 0; i < manifest.batches.length; i++) {
            const b = manifest.batches[i];
            // json
            io_1.IO.writeFile(path.resolve(rootDir, b.json), JSON.stringify(b.files, null, 2));
            // zip
            yield storeZip(rootDir, manifest.version, b.files, path.resolve(rootDir, b.zip));
        }
    });
}
function storeDiffManifest(rootDir, manifest) {
    return __awaiter(this, void 0, void 0, function* () {
        const dir = path.resolve(rootDir, `batch-${manifest.from}-${manifest.to}`);
        io_1.IO.rmdir(dir);
        io_1.IO.mkdir(dir);
        // store manifest.json
        io_1.IO.writeFile(path.resolve(dir, 'manifest.json'), JSON.stringify({
            from: manifest.from,
            to: manifest.to,
            removedFiles: manifest.removedFiles,
            batches: manifest.batches.map(a => {
                return {
                    json: a.json,
                    zip: a.zip
                };
            })
        }, null, 2));
        // store batches (json and zip)
        for (let i = 0; i < manifest.batches.length; i++) {
            const b = manifest.batches[i];
            // json
            io_1.IO.writeFile(path.resolve(rootDir, b.json), JSON.stringify(b.files, null, 2));
            // zip
            yield storeZip(rootDir, manifest.to, b.files, path.resolve(rootDir, b.zip));
        }
    });
}
function generateAndStoreBatchFiles(rootDir, batchMaxSizeMB) {
    return __awaiter(this, void 0, void 0, function* () {
        const listManifests = getListManifests(rootDir, batchMaxSizeMB);
        for (let i = 0; i < listManifests.length; i++) {
            const m = listManifests[i];
            yield storeListManifest(rootDir, m);
        }
        const diffManifests = getDiffManifests(rootDir, batchMaxSizeMB);
        for (let i = 0; i < diffManifests.length; i++) {
            const m = diffManifests[i];
            yield storeDiffManifest(rootDir, m);
        }
    });
}
exports.generateAndStoreBatchFiles = generateAndStoreBatchFiles;
function generateAndStoreBatchFilesForVersion(rootDir, batchMaxSizeMB, version) {
    return __awaiter(this, void 0, void 0, function* () {
        const listManifests = getListManifests(rootDir, batchMaxSizeMB);
        for (let i = 0; i < listManifests.length; i++) {
            const m = listManifests[i];
            if (m.version === version) {
                yield storeListManifest(rootDir, m);
            }
        }
        const diffManifests = getDiffManifests(rootDir, batchMaxSizeMB);
        for (let i = 0; i < diffManifests.length; i++) {
            const m = diffManifests[i];
            if (m.to === version || m.from === version) {
                yield storeDiffManifest(rootDir, m);
            }
        }
    });
}
exports.generateAndStoreBatchFilesForVersion = generateAndStoreBatchFilesForVersion;
//# sourceMappingURL=batch-management.js.map