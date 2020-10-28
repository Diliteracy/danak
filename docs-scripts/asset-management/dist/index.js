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
const logger_1 = require("./src/logging/logger");
const cmd_arguments_1 = require("./src/config/cmd-arguments");
const _ = __importStar(require("lodash"));
const diff_management_1 = require("./src/diff-management");
const batch_management_1 = require("./src/batch-management");
function generateDiff(args) {
    return __awaiter(this, void 0, void 0, function* () {
        const contentFolders = yield diff_management_1.loadContentFolders(args.rootDir, args.hashOverwrite);
        // generate diff
        if (args.diff === 'all') {
            yield diff_management_1.storeAllDiffs(args.rootDir, contentFolders, args.diffOverwrite);
        }
        else {
            const cf = contentFolders.find(a => a.version === args.diff);
            if (_.isNil(cf)) {
                logger_1.Logger.error('ERR', `${args.diff} not found!`);
                return;
            }
            yield diff_management_1.storeDiffsFor(args.rootDir, contentFolders, cf, true);
        }
    });
}
function generateBatch(args) {
    return __awaiter(this, void 0, void 0, function* () {
        if (args.batch === 'all') {
            yield batch_management_1.generateAndStoreBatchFiles(args.rootDir, 100);
        }
        else {
            yield batch_management_1.generateAndStoreBatchFilesForVersion(args.rootDir, 100, args.batch);
        }
    });
}
function main() {
    return __awaiter(this, void 0, void 0, function* () {
        // cmd arguments
        const args = cmd_arguments_1.CmdArguments.parse();
        if (_.isNil(args)) {
            return;
        }
        logger_1.Logger.log('CONFIG', args);
        // get content folders and ensure hash & list files are there
        yield generateDiff(args);
        // create batches for clients
        yield generateBatch(args);
    });
}
main();
//# sourceMappingURL=index.js.map