import { Logger } from './src/logging/logger';
import { CmdArguments } from './src/config/cmd-arguments';
import * as _ from 'lodash';
import { loadContentFolders, storeAllDiffs, storeDiffsFor } from './src/diff-management';
import { generateAndStoreBatchFiles, generateAndStoreBatchFilesForVersion } from './src/batch-management';

async function generateDiff(args: CmdArguments): Promise<void> {
    const contentFolders = await loadContentFolders(args.rootDir, args.hashOverwrite);

    // generate diff
    if (args.diff === 'all') {
        await storeAllDiffs(args.rootDir, contentFolders, args.diffOverwrite);
    } else {
        const cf = contentFolders.find(a => a.version === args.diff);
        if (_.isNil(cf)) {
            Logger.error('ERR', `${args.diff} not found!`);
            return;
        }
        await storeDiffsFor(args.rootDir, contentFolders, cf, true);
    }
}

async function generateBatch(args: CmdArguments): Promise<void> {
    if (args.batch === 'all') {
        await generateAndStoreBatchFiles(args.rootDir, 100);
    } else {
        await generateAndStoreBatchFilesForVersion(args.rootDir, 100, args.batch);
    }
}

async function main(): Promise<void> {
    // cmd arguments
    const args = CmdArguments.parse();
    if (_.isNil(args)) {
        return;
    }
    Logger.log('CONFIG', args);

    // get content folders and ensure hash & list files are there
    await generateDiff(args);

    // create batches for clients
    await generateBatch(args);
}

main();