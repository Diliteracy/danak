<template>
    <editor ref="editor" :onSetETPA="saveParagraphETPA" :mp3-url="mp3url" :etpa-url="etpaurl"></editor>
</template>

<script>
import Editor from 'src/components/Editor'
import { api } from "src/utility/api";
import { isNil, isEmpty } from "lodash";
export default {
    components: {
        Editor
    },
    data() {
        return {
            story: '',
            id: '',
            mp3url: '',
            etpaurl: ''
        }
    },
    async beforeRouteUpdate(to, from, next) {
        await this.load(to.params.story, to.params.paragraphId, true);
        next();
    },
    async mounted() {
        await this.load(this.$route.params.story, this.$route.params.paragraphId, false);
    },
    methods: {
        async load(story, id, userEvent) {
            this.story = story;
            this.id = id;
            var k = await api.getParagraph(this.story, this.id);
            if (isEmpty(k)) {
                this.$router.push({ name: 'story', params: { story: this.story } });
                return;
            }
            this.mp3url = api.getFileUrl(k.mp3Url);
            this.etpaurl = api.getFileUrl(k.etpaUrl);
            this.$q.dialog({
                cancel: false,
                persistent: true,
                message: 'To Continue Press OK',
                title: 'Confirm'
            }).onOk(() => {
                this.$refs.editor.load();
            })
        },
        async saveParagraphETPA(xml) {
            return await api.saveParagraphETPA(this.story, this.id, xml);
        }
    }
}
</script>