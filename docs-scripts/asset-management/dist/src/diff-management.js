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
exports.storeDiffsFor = exports.storeAllDiffs = exports.loadContentFolders = void 0;
const object_helper_1 = require("./util/object-helper");
const io_1 = require("./util/io");
const logger_1 = require("./logging/logger");
const _ = __importStar(require("lodash"));
const path = __importStar(require("path"));
function isContentFolder(folderName) {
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
function getHashFromFile(rootDir, version, files) {
    const hashFilePath = path.resolve(rootDir, `hash-${version}.json`);
    if (!io_1.IO.fileExists(hashFilePath)) {
        return null;
    }
    let hash = null;
    try {
        const hashString = io_1.IO.readFile(hashFilePath);
        hash = JSON.parse(hashString);
    }
    catch (error) {
        logger_1.Logger.error('ERR', error);
        io_1.IO.deleteFile(hashFilePath);
        io_1.IO.deleteFile(path.resolve(rootDir, `list-${version}.json`));
    }
    if (!_.isNil(hash)) {
        // check hash with files
        const diff = object_helper_1.ObjectHelper.diff(files, hash);
        if (diff.keysInSrcNotInDst.length > 0) {
            logger_1.Logger.error('ERR', `There files are not hashed for ${version}!\n${diff.keysInSrcNotInDst.join('\n')}`);
            hash = null;
        }
        else if (diff.keysInDstNotInSrc.length > 0) {
            logger_1.Logger.error('ERR', `These files are hashed but do not exist for ${version}!\n${diff.keysInDstNotInSrc.join('\n')}`);
            hash = null;
        }
    }
    return hash;
}
function generateHash(contentFolder) {
    return __awaiter(this, void 0, void 0, function* () {
        const files = Object.keys(contentFolder.files);
        for (let i = 0; i < files.length; i++) {
            const file = files[i];
            const hash = yield io_1.IO.hashFile(path.resolve(contentFolder.rootDir, contentFolder.name, file), 'md5');
            contentFolder.files[file] = hash;
        }
    });
}
function storeHash(contentFolder) {
    return __awaiter(this, void 0, void 0, function* () {
        const filePath = path.resolve(contentFolder.rootDir, `hash-${contentFolder.version}.json`);
        io_1.IO.writeFile(filePath, JSON.stringify(contentFolder.files, null, 2));
        const listFilePath = path.resolve(contentFolder.rootDir, `list-${contentFolder.version}.json`);
        io_1.IO.writeFile(listFilePath, JSON.stringify({
            files: Object.keys(contentFolder.files)
        }, null, 2));
    });
}
function loadContentFolder(rootDir, folderName, overwriteHash) {
    return __awaiter(this, void 0, void 0, function* () {
        const version = Number(folderName.split('-')[1]);
        const entries = io_1.IO.walk(path.resolve(rootDir, folderName), "**");
        const files = {};
        entries
            // only files
            .filter(e => !e.isDirectory)
            .forEach(e => {
            files[e.relativePath] = '---';
        });
        const x = {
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
        }
        else {
            // generate & store hash
            logger_1.Logger.log('INF', `Now will create hash for ${version}`);
            yield generateHash(x);
            yield storeHash(x);
        }
        return x;
    });
}
function generateDiff(from, to) {
    const res = {
        from: from.version,
        to: to.version,
        deleted: [],
        added: [],
        updated: []
    };
    const diff = object_helper_1.ObjectHelper.diff(from.files, to.files);
    if (diff.keysInDstNotInSrc.length > 0) {
        diff.keysInDstNotInSrc.forEach(a => res.added.push(a));
    }
    if (diff.keysInSrcNotInDst.length > 0) {
        diff.keysInSrcNotInDst.forEach(a => res.deleted.push(a));
    }
    if (diff.keysIntersection.length > 0) {
        diff.keysIntersection.forEach(a => {
            if (from.files[a] !== to.files[a]) {
                res.updated.push(a);
            }
        });
    }
    return res;
}
function storeDiff(rootDir, from, to, overwriteDiff) {
    return __awaiter(this, void 0, void 0, function* () {
        const name = `diff-${from.version}-${to.version}.json`;
        const filePath = path.resolve(rootDir, name);
        if (!io_1.IO.fileExists(filePath) || overwriteDiff) {
            logger_1.Logger.log('INF', `Storing ${name}`);
            const diff = generateDiff(from, to);
            io_1.IO.writeFile(filePath, JSON.stringify(diff, null, 2));
        }
    });
}
function loadContentFolders(rootDir, overwriteHash) {
    return __awaiter(this, void 0, void 0, function* () {
        const res = [];
        const contentFolders = io_1.IO.getDirectories(rootDir).filter(isContentFolder);
        for (let i = 0; i < contentFolders.length; i++) {
            const cf = contentFolders[i];
            const x = yield loadContentFolder(rootDir, cf, overwriteHash);
            res.push(x);
        }
        res.sort((a, b) => a.version - b.version);
        return res;
    });
}
exports.loadContentFolders = loadContentFolders;
function storeAllDiffs(rootDir, contentFolders, overwriteDiff) {
    return __awaiter(this, void 0, void 0, function* () {
        for (let i = 0; i < contentFolders.length; i++) {
            const cf = contentFolders[i];
            for (let j = i + 1; j < contentFolders.length; j++) {
                const cf2 = contentFolders[j];
                yield storeDiff(rootDir, cf, cf2, overwriteDiff);
            }
        }
    });
}
exports.storeAllDiffs = storeAllDiffs;
function storeDiffsFor(rootDir, contentFolders, cf, overwriteDiff) {
    return __awaiter(this, void 0, void 0, function* () {
        for (let i = 0; i < contentFolders.length; i++) {
            const cf2 = contentFolders[i];
            if (cf.version > cf2.version) {
                yield storeDiff(rootDir, cf2, cf, overwriteDiff);
            }
            else if (cf.version < cf2.version) {
                yield storeDiff(rootDir, cf, cf2, overwriteDiff);
            }
        }
    });
}
exports.storeDiffsFor = storeDiffsFor;
//# sourceMappingURL=diff-management.js.map