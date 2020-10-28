"use strict";
Object.defineProperty(exports, "__esModule", { value: true });
exports.Logger = void 0;
class Logger {
    static log(title, message) {
        console.log(title);
        console.log(message);
        console.log('\n----\n');
    }
    static error(title, message) {
        console.error(title);
        console.error(message);
        console.error('\n----\n');
    }
    static warn(title, message) {
        console.warn(title);
        console.warn(message);
        console.warn('\n----\n');
    }
}
exports.Logger = Logger;
//# sourceMappingURL=logger.js.map