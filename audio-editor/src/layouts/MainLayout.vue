<template>
    <q-layout view="lHh Lpr lFf">
        <q-header elevated>
            <q-toolbar>
                <q-btn flat dense round icon="menu" aria-label="Menu" @click="leftDrawerOpen = !leftDrawerOpen" />

                <q-toolbar-title>Audio Editor</q-toolbar-title>

                <div>KCIS - SavadD</div>
            </q-toolbar>
        </q-header>
        <q-drawer v-model="leftDrawerOpen" show-if-above bordered content-class="bg-grey-1">
            <q-list dense>
                <q-item>
                    <q-item-label header>
                        <b>Add New Story</b>
                    </q-item-label>
                </q-item>
                <q-item>
                    <q-item-section>
                        <q-input v-model="newStoryName" label="New Story Name" dense />
                    </q-item-section>
                    <q-item-section side>
                        <q-btn size="sm" color="primary" round title="Add New Story" @click="addStory">+</q-btn>
                    </q-item-section>
                </q-item>
                <hr class="q-mt-lg" />
                <q-item>
                    <q-item-label header>
                        <b>Stories</b>
                    </q-item-label>
                </q-item>
                <q-item v-for="s in stories" :key="s" :to="{name: 'story', params: {story: s}}">
                    <q-item-section>
                        <q-item-label>{{s}}</q-item-label>
                    </q-item-section>
                    <q-item-section side>
                        <q-btn
                            size="sm"
                            color="red"
                            round
                            title="Remove"
                            @click.capture.stop.native.prevent="removeStory(s)"
                        >X</q-btn>
                    </q-item-section>
                </q-item>
            </q-list>
        </q-drawer>

        <q-page-container>
            <router-view />
        </q-page-container>
    </q-layout>
</template>

<script>
import Vue from 'vue'
import PortalVue from 'portal-vue'
Vue.use(PortalVue)
import { api } from "src/utility/api";
import { isEmpty } from "lodash";
export default {
    data() {
        return {
            leftDrawerOpen: false,
            stories: [],
            newStoryName: '',
        }
    },
    mounted() {
        this.$nextTick(async () => {
            this.stories = await api.getStories();
        })
    },
    methods: {
        async addStory() {
            if (isEmpty(this.newStoryName)) {
                this.$q.notify({
                    message: 'Please enter the story name',
                    type: 'negative'
                });
                return;
            }
            var k = await api.addStory(this.newStoryName);
            if (k) {
                this.stories.push(this.newStoryName);
                this.newStoryName = '';
                this.$q.notify({
                    message: 'Story was added',
                    type: 'positive'
                })
            } else {
                this.$q.notify({
                    message: 'Story was not added',
                    type: 'negative'
                })
            }
        },
        async removeStory(story) {
            var k = await api.removeStory(story);
            if (k) {
                var i = this.stories.findIndex(a => a === story);
                this.$q.notify({
                    message: 'Story was removed',
                    type: 'positive'
                })
                if (i > -1) {
                    this.stories.splice(i, 1);
                    if (this.$route.name === 'story' && this.$route.params.story === story) {
                        this.$router.push({ name: 'empty' });
                    }
                }
            } else {
                this.$q.notify({
                    message: 'Story was not removed',
                    type: 'negative'
                })
            }
        }
    }
}
</script>
