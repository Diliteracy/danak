export type Diff = {
    from: number,
    to: number,
    deleted: string[],
    updated: string[],
    added: string[]
}