const fs = require('fs');
const path = require('path');
const svgpath = require('svgpath');
const cheerio = require('cheerio');

/**
 * 
 * @param {Cheerio} filePath 
 */
function fileTo$(filePath) {
    const text = fs.readFileSync(filePath, 'utf8');
    return cheerio.load(text, { xmlMode: true, decodeEntities: false });
}

function $toFile(filePath, $) {
    const text = $.xml();
    return fs.writeFileSync(filePath, text, 'utf8');
}

function Scaler(svgDir, filePath, scaleX, scaleY, decimalPlaces) {
    const $ = fileTo$(filePath);

    this.idToLetter = function (id) {
        if (!id) {
            return id;
        }
        return id.startsWith('_') ? id.substr(1) : id;
    }
    this.letterToId = function (letter) {
        if (!letter) {
            return letter;
        }
        if (letter.length === 0) {
            return letter;
        }
        if (letter.startsWith('_')) {
            return letter;
        }
        return '_' + letter;
    }

    this.getLetterIds = function () {
        var res = [];
        $('event').each((i, e) => {
            const id = $(e).attr('id');
            res.push(id);
        });
        return res;
    }
    this.getLetters = function () {
        return this.getLetterIds().map(this.idToLetter);
    }
    this.getLetterSvgFilePath = function (letter) {
        return path.resolve(svgDir, letter + '.svg');
    }
    this.getExistingLetters = function () {
        const letters = this.getLetters();
        return letters.filter(a => {
            const letterSvgFilePath = this.getLetterSvgFilePath(a);
            return fs.existsSync(letterSvgFilePath);
        });
    }

    this.getLetterInputPathDs = function (letter) {
        const svg$ = fileTo$(this.getLetterSvgFilePath(letter));
        return svg$('path').map((i, e) => {
            return svg$(e).attr('d');
        });
    }
    this.getLetterOutputPaths = function (letter) {
        const elId = 'event#' + this.letterToId(letter);
        return $(elId).find('path');
    }

    this.scaleLetterPaths = function (letter) {
        const inputPathDs = this.getLetterInputPathDs(letter);
        const outputPaths = this.getLetterOutputPaths(letter);
        if (inputPathDs.length !== outputPaths.length) {
            console.error(letter + ' path-d attribute count mismatch!');
            return;
        }
        for (let i = 0; i < inputPathDs.length; i++) {
            const dIn = inputPathDs[i];
            const pOut = $(outputPaths.get(i));
            const dOut = svgpath(dIn).scale(scaleX, scaleY).round(decimalPlaces).toString();
            pOut.attr('d', dOut);
        }
    }

    this.run = function () {
        const existingLetters = this.getExistingLetters();
        existingLetters.forEach(letter => {
            this.scaleLetterPaths(letter);
        });
        $toFile(filePath, $);
    }
}

module.exports = Scaler;