<template>
    <q-page>
        <h4 class="q-ma-sm">{{story}}</h4>
        <hr class="q-my-sm" />
        <div class="row">
            <div class="col-12 col-sm-3">
                <q-list dense>
                    <q-item>
                        <q-item-label header>
                            <b>New Paragraph</b>
                        </q-item-label>
                    </q-item>
                    <q-item>
                        <div class="flex justify-center" style="width: 80%">
                            <q-file
                                class="q-ml-md"
                                v-model="file"
                                label="Select a file"
                                accept=".mp3"
                                @input="v => fileName = v === null || v === undefined ? '' : v.name"
                                dense
                                ref="fileInput"
                            />
                            <q-btn size="sm" color="secondary" class="q-mt-md" label="Add" @click="addParagraph" />
                        </div>
                    </q-item>
                    <hr class="q-mt-lg" />
                    <q-item>
                        <q-item-label header>
                            <b>Paragraphs</b>
                        </q-item-label>
                    </q-item>
                    <q-item
                        v-for="p in paras"
                        :key="p.id"
                        :to="{name: 'paragraph', params: {story: story, paragraphId: p.id}}"
                    >
                        <q-item-section>
                            <q-item-label>{{p.id}}</q-item-label>
                        </q-item-section>
                        <q-item-section side>
                            <q-btn
                                color="red"
                                round
                                title="Remove"
                                size="sm"
                                @click.capture.stop.native.prevent="removeParagraph(p)"
                            >X</q-btn>
                        </q-item-section>
                    </q-item>
                </q-list>
            </div>
            <div class="col-12 col-sm-9">
                <router-view />
            </div>
        </div>
    </q-page>
</template>

<script>
import { api } from "src/utility/api";
import { isNil, isEmpty } from "lodash";
export default {
    data() {
        return {
            story: '',
            file: null,
            fileName: '',
            paras: [],
        };
    },
    async beforeRouteUpdate(to, from, next) {
        await this.load(to.params.story, true);
        next();
    },
    async mounted() {
        await this.load(this.$route.params.story, false);
    },
    methods: {
        async load(story, refresh) {
            this.story = story;
            var k = await api.storyExists(this.story);
            if (!k) {
                this.$router.push({ name: 'empty' });
                return;
            }
            var m = await api.getParagraphs(this.story);
            this.paras.splice(0, this.paras.length);
            m.forEach(a => {
                this.paras.push(a);
            });
        },
        async addParagraph() {
            this.$refs.fileInput.blur();
            if (isNil(this.file) || isNil(this.fileName)) {
                this.$q.notify({
                    message: 'Please select a file',
                    type: 'negative'
                })
                return;
            }
            var k = await api.addParagraph(this.story, this.file, this.fileName);
            if (isNil(k) || isEmpty(k)) {
                this.$q.notify({
                    message: 'Could not add paragraph',
                    type: 'negative'
                })
                return;
            }
            this.paras.push(k);
            this.$q.notify({
                message: 'Paragraph added',
                type: 'positive'
            })
            this.file = null;
            this.fileName = ''
        },
        async removeParagraph(para) {
            if (isNil(para)) {
                this.$q.notify({
                    message: 'Please select a paragraph',
                    type: 'negative'
                })
                return;
            }
            var k = await api.removeParagraph(this.story, para.id);
            if (!k) {
                this.$q.notify({
                    message: 'Could not remove paragraph',
                    type: 'negative'
                })
                return;

            }
            var i = this.paras.findIndex(a => a.id === para.id);
            if (i > -1) {
                this.paras.splice(i, 1);
                this.$q.notify({
                    message: 'Paragraph removed',
                    type: 'positive'
                })
                if (this.$route.name === 'paragraph' && this.$route.params.paragraphId === para.id) {
                    this.$router.push({ name: 'story', params: { story: this.story } });
                }
            }
        }
    }
}
</script>