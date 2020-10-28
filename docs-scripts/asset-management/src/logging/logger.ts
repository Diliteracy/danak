import * as _ from 'lodash';
export class Logger {
    private static m(x): string {
        if (_.isNil(x)) {
            return ''
        }
        if (_.isString(x)) {
            return x;
        }
        if (_.isObject(x) || _.isArray(x)) {
            return JSON.stringify(x, null, 2)
        }
        return x;
    }
    static log(title: string, message: any): void {
        console.log(`${title}: ${Logger.m(message)}`)
    }
    static error(title: string, message: any): void {
        console.error(`${title}: ${Logger.m(message)}`)
    }
    static warn(title: string, message: any): void {
        console.warn(`${title}: ${Logger.m(message)}`)
    }
}