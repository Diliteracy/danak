import { NestFactory } from '@nestjs/core';
import { AppModule } from './app.module';
import { NestExpressApplication } from '@nestjs/platform-express';
import { resolve } from 'path';
import { existsSync, mkdirSync } from 'fs';
const ejs = require('ejs')

async function bootstrap() {
    const app = await NestFactory.create<NestExpressApplication>(AppModule);
    app.enableCors();
    app.useStaticAssets(resolve('./public'));
    if (!existsSync('./spa')) {
        mkdirSync('./spa');
    }
    app.useStaticAssets(resolve('./spa'));
    app.setBaseViewsDir(resolve('./spa'));
    app.setViewEngine('ejs');
    app.engine('html', ejs.renderFile);
    setTimeout(() => {
        console.log('Getting things ready...')
        console.log('Done.');
        console.log('Please open http://localhost:10300/app in your browser!');
    }, 1800);
    await app.listen(10300);
}
bootstrap();