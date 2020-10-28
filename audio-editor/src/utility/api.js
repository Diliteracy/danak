import Axios from 'axios';
class Api {
    constructor() {
        this.baseUrl = 'http://localhost:10300';
    }
    getUrl(prefix, path) {
        prefix = prefix.startsWith('/') ? prefix.substr(1) : prefix;
        path = path.startsWith('/') ? path.substr(1) : path;
        return `${this.baseUrl}/${prefix}/${path}`;
    }
    getFileUrl(fileUrl) {
        fileUrl = fileUrl.startsWith('/') ? fileUrl.substr(1) : fileUrl;
        return `${this.baseUrl}/${fileUrl}`;
    }
    async getStories() {
        var url = this.getUrl('app', 'getStories');
        var k = await Axios.post(url);
        return k.data;
    }
    async storyExists(story) {
        var url = this.getUrl('app', 'storyExists');
        var k = await Axios.post(url, {
            story: story
        });
        return k.data;
    }
    async addStory(story) {
        var url = this.getUrl('app', 'addStory');
        var k = await Axios.post(url, {
            story: story
        });
        return k.data;
    }
    async removeStory(story) {
        var url = this.getUrl('app', 'removeStory');
        var k = await Axios.post(url, {
            story: story
        });
        return k.data;
    }
    async renameStory(story, newName) {
        var url = this.getUrl('app', 'renameStory');
        var k = await Axios.post(url, {
            story: story,
            newName: newName
        });
        return k.data;
    }
    async getParagraphs(story) {
        var url = this.getUrl('app', 'getParagraphs');
        var k = await Axios.post(url, {
            story: story
        });
        return k.data;
    }
    async paragraphExists(story, id) {
        var url = this.getUrl('app', 'paragraphExists');
        var k = await Axios.post(url, {
            story: story,
            id: id
        });
        return k.data;
    }
    async getParagraph(story, id) {
        var url = this.getUrl('app', 'getParagraph');
        var k = await Axios.post(url, {
            story: story,
            id: id
        });
        return k.data;
    }
    async addParagraph(story, file, fileName) {
        var url = this.getUrl('app', 'addParagraph');
        var fd = new FormData();
        fd.append('file', file);
        fd.append('story', story);
        fd.append('fileName', fileName);
        var k = await Axios.post(url, fd, {
            headers: {
                'Content-Type': 'multipart/form-data'
            }
        });
        return k.data;
    }
    async removeParagraph(story, id) {
        var url = this.getUrl('app', 'removeParagraph');
        var k = await Axios.post(url, {
            story: story,
            id: id
        });
        return k.data;
    }
    async saveParagraphETPA(story, id, xml) {
        var url = this.getUrl('app', 'saveParagraphETPA');
        var k = await Axios.post(url, {
            story: story,
            id: id,
            xml: xml
        });
        return k.data;
    }
}
const api = new Api();
export { api }