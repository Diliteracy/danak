import { Controller, Post, UseInterceptors, UploadedFile, Req, Render, Get } from '@nestjs/common';
import { FileInterceptor } from "@nestjs/platform-express";
import { AppService } from './app.service';
import { Paragraph } from './Paragraph';

@Controller("/app")
export class AppController {
    constructor(private readonly appService: AppService) { }
    @Get()
    @Render("index.html")
    async index() {
        return {};
    }
    @Post("/getStories")
    getStories(): Array<string> {
        return this.appService.getStories();
    }
    @Post("/storyExists")
    storyExists(@Req() request): boolean {
        return this.appService.storyExists(request.body.story);
    }
    @Post("/addStory")
    addStory(@Req() request): boolean {
        return this.appService.addStory(request.body.story);
    }
    @Post("/removeStory")
    removeStory(@Req() request): boolean {
        return this.appService.removeStory(request.body.story);
    }
    @Post("/renameStory")
    renameStory(@Req() request): boolean {
        return this.appService.renameStory(request.body.story, request.body.newName);
    }
    @Post('/getParagraphs')
    getParagraphs(@Req() request): Array<Paragraph> {
        return this.appService.getParagraphs(request.body.story);
    }
    @Post("/paragraphExists")
    paragraphExists(@Req() request): boolean {
        return this.appService.paragraphExists(request.body.story, request.body.id);
    }
    @Post("/getParagraph")
    getParagraph(@Req() request): Paragraph {
        return this.appService.getParagraph(request.body.story, request.body.id);
    }
    @Post("/addParagraph")
    @UseInterceptors(FileInterceptor("file"))
    addParagraph(@Req() request, @UploadedFile() file): Paragraph {
        return this.appService.addParagraph(file, request.body.story, request.body.fileName);
    }
    @Post("/removeParagraph")
    removeParagraph(@Req() request): boolean {
        return this.appService.removeParagraph(request.body.story, request.body.id);
    }
    @Post("/saveParagraphETPA")
    saveParagraphETPA(@Req() request): boolean {
        return this.appService.saveParagraphETPA(request.body.story, request.body.id, request.body.xml);
    }
}
