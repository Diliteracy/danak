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
exports.Logger = void 0;
const _ = __importStar(require("lodash"));
class Logger {
    static m(x) {
        if (_.isNil(x)) {
            return '';
        }
        if (_.isString(x)) {
            return x;
        }
        if (_.isObject(x) || _.isArray(x)) {
            return JSON.stringify(x, null, 2);
        }
        return x;
    }
    static log(title, message) {
        console.log(`${title}: ${Logger.m(message)}`);
    }
    static error(title, message) {
        console.error(`${title}: ${Logger.m(message)}`);
    }
    static warn(title, message) {
        console.warn(`${title}: ${Logger.m(message)}`);
    }
}
exports.Logger = Logger;
//# sourceMappingURL=logger.js.map