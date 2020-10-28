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
Object.defineProperty(exports, "__esModule", { value: true });
exports.CmdArguments = void 0;
const _ = __importStar(require("lodash"));
const commander = __importStar(require("commander"));
class CmdArguments {
    constructor() {
        this.rootDir = '';
    }
    /**
     * @returns {CmdArguments}
     */
    static parse() {
        const program = new commander.Command();
        program
            .requiredOption('-r, --root-path <rootPath>', '[Required] Root directory path containing content folders.')
            .option('-ho, --hash-overwrite', '[Optional] Overwrite hash files.')
            .option('-do, --diff-overwrite', '[Optional] Overwrite diff files.')
            .option('-d, --diff <version>', '[Optional] Create diff files. Does NOT overwrite already made diffs. all or a version number')
            .option('-c, --batch <version>', '[Optional] Creates and overwrites batch files. all or a version number');
        program.parse(process.argv);
        if (_.isNil(program.rootPath)) {
            program.outputHelp();
            return null;
        }
        const res = new CmdArguments();
        // root path
        res.rootDir = program.rootPath;
        res.hashOverwrite = program.hashOverwrite;
        res.diffOverwrite = program.diffOverwrite;
        const d = program.diff;
        if (_.isNil(d)) {
            res.diff = 'all';
        }
        else {
            if (d.toLowerCase().trim() === 'all') {
                res.diff = 'all';
            }
            else {
                const v = Number(d);
                if (isNaN(v)) {
                    console.error('Invalid argument for --diff');
                    return null;
                }
                else {
                    res.diff = v;
                }
            }
        }
        const x = program.batch;
        if (_.isNil(x)) {
            res.batch = 'all';
        }
        else {
            if (x.toLowerCase().trim() === 'all') {
                res.batch = 'all';
            }
            else {
                const v = Number(x);
                if (isNaN(v)) {
                    console.error('Invalid argument for --batch');
                    return null;
                }
                else {
                    res.batch = v;
                }
            }
        }
        return res;
    }
}
exports.CmdArguments = CmdArguments;
//# sourceMappingURL=cmd-arguments.js.map