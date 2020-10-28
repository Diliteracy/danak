import * as _ from 'lodash'

export class ObjectHelper {
    static diff(src: object, dst: object): ObjectDiff {
        const res = new ObjectDiff();
        res.srcObject = src;
        res.dstObject = dst;
        Object.keys(src).forEach(s => {
            if (_.isUndefined(dst[s])) {
                res.keysInSrcNotInDst.push(s);
            } else {
                res.keysIntersection.push(s);
            }
        })
        Object.keys(dst).forEach(d => {
            if (_.isUndefined(src[d])) {
                res.keysInDstNotInSrc.push(d);
            }
        })
        return res;
    }
}

export class ObjectDiff {
    srcObject: object;
    dstObject: object;
    keysInSrcNotInDst: string[];
    keysInDstNotInSrc: string[];
    keysIntersection: string[];

    constructor() {
        this.srcObject = null;
        this.dstObject = null;
        this.keysInSrcNotInDst = [];
        this.keysInDstNotInSrc = [];
        this.keysIntersection = [];
    }
}