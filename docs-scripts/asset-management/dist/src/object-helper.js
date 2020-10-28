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
exports.ObjectDiff = exports.ObjectHelper = void 0;
const _ = __importStar(require("lodash"));
class ObjectHelper {
    static diff(src, dst) {
        const res = new ObjectDiff();
        res.srcObject = src;
        res.dstObject = dst;
        Object.keys(src).forEach(s => {
            if (_.isUndefined(dst[s])) {
                res.keysInSrcNotInDst.push(s);
            }
            else {
                res.keysIntersection.push(s);
            }
        });
        Object.keys(dst).forEach(d => {
            if (_.isUndefined(src[d])) {
                res.keysInDstNotInSrc.push(d);
            }
        });
        return res;
    }
}
exports.ObjectHelper = ObjectHelper;
class ObjectDiff {
    constructor() {
        this.srcObject = null;
        this.dstObject = null;
        this.keysInSrcNotInDst = [];
        this.keysInDstNotInSrc = [];
        this.keysIntersection = [];
    }
}
exports.ObjectDiff = ObjectDiff;
//# sourceMappingURL=object-helper.js.map