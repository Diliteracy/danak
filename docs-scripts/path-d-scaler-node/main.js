const fs = require('fs');
const _ = require('lodash');
const Scaler = require('./Scaler');

function main(args) {
    const scaleX = parseFloat(args[0]) || 1;
    const scaleY = parseFloat(args[1]) || 1;
    const decimalPlaces = parseFloat(args[2]) || 4;
    const svgDir = args[3];
    if (_.isEmpty(svgDir)) {
        console.error("Please enter svg files` directory");
        return;
    }
    if (!fs.existsSync(svgDir)) {
        console.error("Svg files` directory does not exist");
        return;
        
    }
    const filePath = args[4];
    if (_.isEmpty(filePath)) {
        console.error("Please enter input file");
        return;
    }
    if (!fs.existsSync(filePath)) {
        console.error("Input file does not exist");
        return;
        
    }

    const scaler = new Scaler(svgDir, filePath, scaleX, scaleY, decimalPlaces);
    scaler.run();
}

module.exports = main;