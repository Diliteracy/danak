import { Injectable } from '@nestjs/common';
import { readdirSync, writeFileSync, unlinkSync, mkdirSync, existsSync, lstatSync, rmdirSync, renameSync } from "fs";
import { join, parse } from "path";
import { Paragraph } from './Paragraph';
// const crypto = require("crypto");

@Injectable()
export class AppService {
    baseDir: string;
    constructor() {
        this.baseDir = './public';
        if (!existsSync(this.baseDir)) {
            mkdirSync(this.baseDir);
        }
    }
    getStories(): Array<string> {
        var res = readdirSync(this.baseDir)
            .filter(a => lstatSync(join(this.baseDir, a)).isDirectory());
        res.sort((a, b) => {
            if (a.length > b.length) {
                return 1;
            }
            if (a.length < b.length) {
                return -1;
            }
            if (a < b) {
                return -1;
            }
            if (a > b) {
                return 1;
            }
            return 0;
        });
        return res;
    }
    storyExists(story: string): boolean {
        return existsSync(join(this.baseDir, story));
    }
    addStory(story: string): boolean {
        var dir = join(this.baseDir, story);
        if (existsSync(dir)) {
            return false;
        }
        mkdirSync(dir);
        return true;
    }
    removeStory(story: string): boolean {
        var dir = join(this.baseDir, story);
        if (!existsSync(dir)) {
            return false;
        }
        rmdirSync(dir);
        return true;
    }
    renameStory(story: string, newName: string): boolean {
        var dir = join(this.baseDir, story);
        if (!existsSync(dir)) {
            return false;
        }
        var newDir = join(this.baseDir, newName);
        renameSync(dir, newDir);
        return true;
    }
    getParagraphs(story: string): Array<Paragraph> {
        var res = new Array<Paragraph>();
        var dir = join(this.baseDir, story);
        if (!existsSync(dir)) {
            return res;
        }
        var ids = readdirSync(dir).filter(a => lstatSync(join(dir, a)).isFile()).map(a => parse(a).name);
        var uniqueIds = Array.from(new Set(ids));
        uniqueIds.sort((a, b) => {
            if (a.length > b.length) {
                return 1;
            }
            if (a.length < b.length) {
                return -1;
            }
            if (a < b) {
                return -1;
            }
            if (a > b) {
                return 1;
            }
            return 0;
        });
        uniqueIds.forEach(id => {
            var p = new Paragraph();
            p.id = id;
            p.etpaFileName = `${id}.etpa`;
            p.etpaUrl = `/${story}/${p.etpaFileName}`;
            p.mp3FileName = `${id}.mp3`;
            p.mp3Url = `/${story}/${p.mp3FileName}`;

            if (!existsSync(join(dir, p.mp3FileName))) {
                return;
            }

            if (!existsSync(join(dir, p.etpaFileName))) {
                var xml = `
<?xml version="1.0" encoding="utf-8"?>
<xml>
	<creator program="KCIS-SavadD"/>
	<timings text=""/>
</xml>
            `;
                writeFileSync(join(dir, p.etpaFileName), xml);
            }
            res.push(p);
        });
        return res;
    }
    paragraphExists(story: string, id: string): boolean {
        var mp3FilePath = join(this.baseDir, story, `${id}.mp3`);
        return existsSync(mp3FilePath);
    }
    getParagraph(story: string, id: string): Paragraph {
        var list = this.getParagraphs(story);
        return list.find(a => a.id === id);
    }
    addParagraph(mp3File, story: string, mp3FileName: string): Paragraph {
        var id = parse(mp3FileName).name;
        if (this.paragraphExists(story, id)) {
            return null;
        }
        var res = new Paragraph();
        res.id = id;
        res.mp3FileName = mp3FileName;
        res.mp3Url = `/${story}/${res.mp3FileName}`;
        res.etpaFileName = `${id}.etpa`;
        res.etpaUrl = `/${story}/${res.etpaFileName}`;

        // write etpa file
        var xml = `
<?xml version="1.0" encoding="utf-8"?>
<xml>
	<creator program="KCIS-SavadD"/>
	<timings text=""/>
</xml>
            `;
        writeFileSync(join(this.baseDir, story, res.etpaFileName), xml);

        // write mp3 file
        writeFileSync(join(this.baseDir, story, res.mp3FileName), mp3File.buffer);

        return res;
    }
    removeParagraph(story: string, id: string): boolean {
        if (!this.paragraphExists(story, id)) {
            return false;
        }

        // remove etpa file
        unlinkSync(join(this.baseDir, story, `${id}.etpa`));

        // remove mp3 file
        unlinkSync(join(this.baseDir, story, `${id}.mp3`));

        return true;
    }
    saveParagraphETPA(story: string, id: string, xml: string): boolean {
        if (!this.paragraphExists(story, id)) {
            return false;
        }

        // write etpa file
        writeFileSync(join(this.baseDir, story, `${id}.etpa`), xml);

        return true;
    }
    // generateId(len) {
    //     return crypto.randomBytes(Math.ceil(len / 2)).toString('hex');
    // }
}