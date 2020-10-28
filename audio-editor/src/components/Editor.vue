<template>
    <div class="full-width">
        <q-card>
            <q-card-section>
                <div class="flex items-center">
                    <q-file
                        style="width: 100px"
                        class="q-mx-xs"
                        label="Open ETPA"
                        accept=".etpa"
                        @input="v => openETPA(v)"
                        ref="fileInput"
                        title="Control > O"
                    />
                    <q-btn
                        color="green"
                        class="q-mx-xs"
                        @click="saveETPA"
                        label="Save & Copy to Clipboard"
                        title="Control > S"
                    />
                    <q-input
                        class="q-ml-md col-grow"
                        ref="textInput"
                        v-model="text"
                        title="Control > J"
                        label="Paragraph Text"
                    />
                </div>
            </q-card-section>
            <q-card-section>
                <div class="full-width">
                    <div ref="zoomview" style="height: 250px;"></div>
                    <div ref="overview" style="height: 90px;"></div>
                </div>
            </q-card-section>
            <q-card-section class="flex items-center">
                <audio ref="audio" controls="controls"></audio>
                <q-btn color="primary" class="q-mx-xs" @click="zoomIn" label="Zoom In" title="Control > +" />
                <q-btn color="primary" class="q-mx-xs" @click="zoomOut" label="Zoom Out" title="Control > -" />
                <q-btn color="primary" class="q-mx-xs" @click="addEmptySegment" label="Add Segment" title="+" />
                <div class="flex col-grow justify-end items-center">
                    <q-input v-model="seekValue" width="60" class="q-mx-lg" ref="seekInput" title="Control > F" />
                    <q-btn color="primary" class="q-mx-xs" @click="seek" label="Seek" title="Control > Enter" />
                </div>
            </q-card-section>
            <q-card-section>
                <q-markup-table>
                    <thead>
                        <tr>
                            <th>Label</th>
                            <th width="150">Start time</th>
                            <th width="150">End time</th>
                            <th width="200">Operations</th>
                        </tr>
                    </thead>
                    <tbody>
                        <tr v-for="s in segmentsReverse" :key="s.id">
                            <td>
                                <q-input :value="s.labelText" @input="v => updateSegmentLabel(s.id, v)" />
                            </td>
                            <td>
                                <q-input :value="s.startTime" @input="v => updateSegmentStartTime(s.id, v)" />
                            </td>
                            <td>
                                <q-input :value="s.endTime" @input="v => updateSegmentEndTime(s.id, v)" />
                            </td>
                            <td>
                                <q-btn
                                    color="secondary"
                                    label="Play"
                                    class="q-mx-xs"
                                    title="Play Segment"
                                    @click="playSegment(s.id)"
                                />
                                <q-btn
                                    color="deep-orange"
                                    label="Remove"
                                    class="q-mx-xs"
                                    title="Remove Segment"
                                    @click="removeSegment(s.id)"
                                />
                            </td>
                        </tr>
                    </tbody>
                </q-markup-table>
            </q-card-section>
        </q-card>
    </div>
</template>

<script>
import { uid, copyToClipboard } from "quasar";
import { bind } from "src/utility/keyboard";
import { js2xml, xml2js } from "xml-js";
import Axios from 'axios';
import Peaks from 'peaks.js';
import { getMethods } from "src/utility/getMethods";
import { isNil } from "lodash";
const AudioContext = window.AudioContext || window.webkitAudioContext;
export default {
    props: {
        mp3Url: {
            default: ''
        },
        etpaUrl: {
            default: ''
        },
        onSetETPA: {
            default() {
                return null;
            }
        }
    },
    data() {
        return {
            instance: null,
            segments: [],
            seekValue: 0,
            text: '',
        };
    },
    mounted() {
        this.bindKeys();
    },
    methods: {
        bindKeys() {
            bind('+', () => {
                this.addEmptySegment();
                return false;
            });
            bind(['command++', 'ctrl++'], () => {
                this.zoomIn();
                return false;
            });
            bind(['command+-', 'ctrl+-'], () => {
                this.zoomOut();
                return false;
            });
            bind(['command+g', 'ctrl+g'], () => {
                this.seek();
                return false;
            });
            bind('tab', () => {
                return false;
            });
            bind('enter', () => {
                if (this.instance.player.isPlaying()) {
                    this.instance.player.pause();
                } else {
                    this.instance.player.play();
                }
                return false;
            });
            bind(['command+f', 'ctrl+f'], () => {
                this.$refs.seekInput.focus();
                this.$refs.seekInput.select();
                return false;
            });
            bind(['command+j', 'ctrl+j'], () => {
                this.$refs.textInput.focus();
                this.$refs.textInput.select();
                return false;
            })
            bind(['command+s', 'ctrl+s'], () => {
                this.saveETPA();
                return false;
            })
            bind(['command+o', 'ctrl+o'], () => {
                this.$refs.fileInput.pickFiles();
                return false;
            })
        },
        zoomIn() {
            this.instance.zoom.zoomIn();
        },
        zoomOut() {
            this.instance.zoom.zoomOut();
        },
        seek() {
            if (this.seekValue < 0) {
                this.seekValue = 0;
            }
            var v = parseFloat(this.seekValue);
            if (!Number.isNaN(v)) {
                this.instance.player.seek(v);
            } else {
                this.seekValue = 0;
            }
        },
        setUrl(value) {
            var audio = this.$refs.audio;
            var sourceHtml = `<source type="audio/mpeg" src="${value}" />`;
            audio.innerHTML = sourceHtml;
            audio.load();
        },
        unload() {
            // if (this.instance !== null && this.instance !== undefined) {
            //     this.instance.views.destroyZoomview();
            //     this.instance.views.destroyOverview();
            //     this.instance.destroy();
            // }
            this.removeAllSegments();
            this.seekValue = 0;
            this.text = '';
        },
        load() {
            this.unload();

            // set mp3 url
            this.setUrl(this.mp3Url);

            // audio context
            if (isNil(this.instance)) {
                const options = {
                    containers: {
                        overview: this.$refs.overview,
                        zoomview: this.$refs.zoomview
                    },
                    mediaElement: this.$refs.audio,
                    webAudio: {
                        // audioContext: new AudioContext()
                        audioContext: new AudioContext()
                    },
                    waveformBuilderOptions: {
                        scale: 32
                    },
                    zoomLevels: [32, 64, 128, 256],
                    keyboard: true,
                    showPlayheadTime: true,
                };
                Peaks.init(options, async (err, instance) => {
                    // check if there's any error
                    if (err) {
                        console.error(err.message);
                        return;
                    }

                    // set instance
                    this.instance = instance;

                    this.instance.on('segments.dragged', (segment, startMarker) => {
                        var s = this.segments.find(a => a.id === segment.id);
                        if (s) {
                            s.startTime = segment.startTime;
                            s.endTime = segment.endTime;
                        }
                    });

                    // load etpa
                    var ff = await Axios.get(`${this.etpaUrl}?timestamp=${new Date().getTime()}`);
                    this.loadETPAFromXml(ff.data);
                });
            } else {
                this.instance.setSource({
                    mediaUrl: this.mp3Url,
                    webAudio: {
                        audioContext: new AudioContext(),
                    }
                }, async (err) => {
                    // check if there's any error
                    if (err) {
                        console.error(err.message);
                        return;
                    }

                    // load etpa
                    var ff = await Axios.get(`${this.etpaUrl}?timestamp=${new Date().getTime()}`);
                    this.loadETPAFromXml(ff.data);
                })
            }
        },
        // segment methods ........................................................
        addEmptySegment() {
            var currentTime = this.instance.player.getCurrentTime();
            this.addSegment(uid(), currentTime, currentTime + 0.5, 'New');
        },
        addSegment(id, startTime, endTime, labelText) {
            var item = {
                id: id,
                startTime: parseFloat(startTime.toString()),
                endTime: parseFloat(endTime.toString()),
                labelText: labelText,
                editable: true
            };
            this.instance.segments.add(item);
            this.segments.push(item);
        },
        updateSegmentLabel(id, v) {
            var segment = this.instance.segments.getSegment(id);
            var s = this.segments.find(a => a.id === id);
            if (s && segment) {
                segment.update({ labelText: v })
                s.labelText = v;
            }
        },
        updateSegmentStartTime(id, v) {
            var segment = this.instance.segments.getSegment(id);
            var s = this.segments.find(a => a.id === id);
            if (s && segment) {
                var startTime = parseFloat(v);
                var duration = this.instance.player.getDuration();
                startTime = Math.min(Math.max(0, startTime), duration);
                if (startTime >= segment.endTime) {
                    startTime = segment.endTime - 0.01;
                }

                segment.update({ startTime: startTime })
                s.startTime = startTime;
            }
        },
        updateSegmentEndTime(id, v) {
            var segment = this.instance.segments.getSegment(id);
            var s = this.segments.find(a => a.id === id);
            if (s && segment) {
                var endTime = parseFloat(v);
                var duration = this.instance.player.getDuration();
                endTime = Math.min(Math.max(0, endTime), duration);
                if (endTime <= segment.startTime) {
                    endTime = segment.startTime + 0.01;
                }

                segment.update({ endTime: endTime })
                s.endTime = endTime;
            }
        },
        playSegment(id) {
            var segment = this.instance.segments.getSegment(id);
            this.instance.player.playSegment(segment);
        },
        removeSegment(id) {
            if (this.instance !== null && this.instance !== undefined) {
                this.instance.segments.removeById(id);
            }
            var i = this.segments.findIndex(a => a.id === id);
            if (i > -1) {
                this.segments.splice(i, 1);
            }
        },
        removeAllSegments() {
            if (this.instance !== null && this.instance !== undefined) {
                this.instance.segments.removeAll();
            }
            this.segments.splice(0, this.segments.length);
        },
        // end of segment methods ................................................
        readXml(xml) {
            var js = xml2js(xml);
            var elList = js.elements[0].elements;
            var timings = elList.find(a => a.type === 'element' && a.name === 'timings');
            var res = { text: '', segments: [] };
            if (timings) {
                res.text = timings.attributes.text;
                if (timings.elements) {
                    timings.elements.forEach(a => {
                        var x = a.attributes;
                        res.segments.push({
                            id: uid(),
                            startTime: x.start,
                            endTime: x.end,
                            labelText: x.text,
                            editable: true
                        });
                    });
                }
            }
            return res;
        },
        writeXml(segments, text) {
            var timings = [];
            for (let i = 0; i < segments.length; i++) {
                const s = segments[i];
                timings.push({
                    type: 'element',
                    name: 'timing',
                    attributes: {
                        id: i,
                        start: s.startTime,
                        end: s.endTime,
                        text: s.labelText
                    }
                });
            }
            var js = {
                declaration: {
                    attributes: {
                        version: '1.0',
                        encoding: 'utf-8'
                    }
                },
                elements: [
                    {
                        type: 'element',
                        name: 'xml',
                        elements: [
                            {
                                type: 'element',
                                name: 'creator',
                                attributes: {
                                    program: 'KCIS-SavadD'
                                }
                            },
                            {
                                type: 'element',
                                name: 'timings',
                                attributes: {
                                    text: text
                                },
                                elements: timings
                            }
                        ]
                    },
                ],
            };
            var xml = js2xml(js, {
                spaces: '\t',
            });
            return xml;
        },
        loadETPAFromXml(xml) {
            var js = this.readXml(xml);
            this.text = js.text;
            this.removeAllSegments();
            js.segments.forEach(s => {
                this.addSegment(uid(), s.startTime, s.endTime, s.labelText)
            });
        },
        openETPA(file) {
            this.$refs.fileInput.blur();
            var reader = new FileReader();
            reader.onload = e => {
                var xml = e.target.result;
                this.loadETPAFromXml(xml);
            }
            reader.readAsText(file)
        },
        async saveETPA() {
            var xml = this.writeXml(this.segments, this.text);
            var res = await this.onSetETPA(xml);
            if (res === true) {
                await copyToClipboard(xml);
                this.$q.notify({
                    message: 'Changes are saved. Copied to clipboard',
                    type: 'positive'
                });
            }
            return {
                xml: xml,
                res: res
            };
        },
    },
    computed: {
        segmentsReverse() {
            var res = [];
            for (let i = this.segments.length - 1; i >= 0; i--) {
                res.push(this.segments[i]);
            }
            return res;
        }
    }
}
</script>