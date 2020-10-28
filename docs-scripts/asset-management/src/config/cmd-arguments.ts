import * as _ from 'lodash'
import * as commander from 'commander'

export class CmdArguments {
    rootDir: string;
    hashOverwrite: boolean;
    diffOverwrite: boolean;
    diff: 'all' | number;
    batch: 'all' | number;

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
            .option('-c, --batch <version>', '[Optional] Creates and overwrites batch files. all or a version number')
        program.parse(process.argv)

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
        } else {
            if (d.toLowerCase().trim() === 'all') {
                res.diff = 'all';
            } else {
                const v = Number(d);
                if (isNaN(v)) {
                    console.error('Invalid argument for --diff')
                    return null;
                } else {
                    res.diff = v;
                }
            }
        }

        const x = program.batch;
        if (_.isNil(x)) {
            res.batch = 'all';
        } else {
            if (x.toLowerCase().trim() === 'all') {
                res.batch = 'all';
            } else {
                const v = Number(x);
                if (isNaN(v)) {
                    console.error('Invalid argument for --batch')
                    return null;
                } else {
                    res.batch = v;
                }
            }
        }
        return res;
    }
}