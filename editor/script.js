/**
 * Just Beat It - Note Editor
 * Browser-based note placement tool for the rhythm game
 */

// Constants
const BPM = 120;
const BEATS_PER_BAR = 4;
const SUBDIVISIONS = 2; // 8th notes (2 per beat)
const CELLS_PER_BAR = BEATS_PER_BAR * SUBDIVISIONS; // 8
const BARS_PER_PHRASE = 8;
const TOTAL_CELLS = CELLS_PER_BAR * BARS_PER_PHRASE; // 64

const EIGHTH_NOTE_MS = (60 * 1000) / BPM / SUBDIVISIONS; // 250ms

const LANES = ['bass', 'snare', 'hihat'];

// State
let phrases = [createEmptyPhrase()];
let currentPhraseIndex = 0;
let isPlaying = false;
let playbackTimer = null;
let audioContext = null;
let audioBuffers = {};

// DOM Elements
const grid = document.getElementById('grid');
const barNumbers = document.querySelector('.bar-numbers');
const phraseInfo = document.getElementById('phraseInfo');
const playBtn = document.getElementById('playBtn');
const stopBtn = document.getElementById('stopBtn');
const prevPhraseBtn = document.getElementById('prevPhrase');
const nextPhraseBtn = document.getElementById('nextPhrase');
const addPhraseBtn = document.getElementById('addPhrase');
const exportBtn = document.getElementById('exportBtn');
const importBtn = document.getElementById('importBtn');
const importInput = document.getElementById('importInput');
const clearBtn = document.getElementById('clearBtn');
const playhead = document.getElementById('playhead');

// Initialize
document.addEventListener('DOMContentLoaded', () => {
    initAudio();
    renderBarNumbers();
    renderGrid();
    updatePhraseInfo();
    setupEventListeners();
});

function createEmptyPhrase() {
    return {
        bass: new Array(TOTAL_CELLS).fill(false),
        snare: new Array(TOTAL_CELLS).fill(false),
        hihat: new Array(TOTAL_CELLS).fill(false)
    };
}

function initAudio() {
    audioContext = new (window.AudioContext || window.webkitAudioContext)();

    // Load sound files
    const sounds = {
        bass: 'sounds/bassdrum.wav',
        snare: 'sounds/snaredrum.wav',
        hihat: 'sounds/hihatdrum.wav'
    };

    Object.entries(sounds).forEach(([name, path]) => {
        fetch(path)
            .then(response => response.arrayBuffer())
            .then(arrayBuffer => audioContext.decodeAudioData(arrayBuffer))
            .then(audioBuffer => {
                audioBuffers[name] = audioBuffer;
                console.log(`Loaded: ${name}`);
            })
            .catch(err => console.error(`Failed to load ${name}:`, err));
    });
}

function playSound(type) {
    if (!audioBuffers[type] || !audioContext) return;

    const source = audioContext.createBufferSource();
    source.buffer = audioBuffers[type];
    source.connect(audioContext.destination);
    source.start(0);
}

function renderBarNumbers() {
    barNumbers.innerHTML = '';
    for (let bar = 1; bar <= BARS_PER_PHRASE; bar++) {
        const div = document.createElement('div');
        div.className = 'bar-number';
        div.textContent = `${bar}小節`;
        div.style.width = `${CELLS_PER_BAR * 42}px`; // cell width + gap
        barNumbers.appendChild(div);
    }
}

function renderGrid() {
    grid.innerHTML = '';
    const phrase = phrases[currentPhraseIndex];

    LANES.forEach(lane => {
        const laneDiv = document.createElement('div');
        laneDiv.className = 'lane';
        laneDiv.dataset.lane = lane;

        for (let i = 0; i < TOTAL_CELLS; i++) {
            const cell = document.createElement('div');
            cell.className = 'cell';
            cell.dataset.index = i;
            cell.dataset.lane = lane;

            // Add bar separator
            if (i % CELLS_PER_BAR === 0) {
                cell.classList.add('bar-start');
            }

            // Add beat highlight (every 2 cells = 1 beat)
            if (i % SUBDIVISIONS === 0) {
                cell.classList.add('beat-start');
            }

            // Set active state
            if (phrase[lane][i]) {
                cell.classList.add('active', lane);
            }

            cell.addEventListener('click', () => toggleNote(lane, i));
            laneDiv.appendChild(cell);
        }

        grid.appendChild(laneDiv);
    });
}

function toggleNote(lane, index) {
    const phrase = phrases[currentPhraseIndex];
    phrase[lane][index] = !phrase[lane][index];

    // Update cell visually
    const cell = grid.querySelector(`.lane[data-lane="${lane}"] .cell[data-index="${index}"]`);
    if (phrase[lane][index]) {
        cell.classList.add('active', lane);
        playSound(lane); // Preview sound
    } else {
        cell.classList.remove('active', lane);
    }
}

function updatePhraseInfo() {
    phraseInfo.textContent = `楽節 ${currentPhraseIndex + 1} / ${phrases.length}`;
    prevPhraseBtn.disabled = currentPhraseIndex === 0;
    nextPhraseBtn.disabled = currentPhraseIndex === phrases.length - 1;
}

function setupEventListeners() {
    prevPhraseBtn.addEventListener('click', () => {
        if (currentPhraseIndex > 0) {
            currentPhraseIndex--;
            renderGrid();
            updatePhraseInfo();
        }
    });

    nextPhraseBtn.addEventListener('click', () => {
        if (currentPhraseIndex < phrases.length - 1) {
            currentPhraseIndex++;
            renderGrid();
            updatePhraseInfo();
        }
    });

    addPhraseBtn.addEventListener('click', () => {
        phrases.push(createEmptyPhrase());
        currentPhraseIndex = phrases.length - 1;
        renderGrid();
        updatePhraseInfo();
    });

    playBtn.addEventListener('click', startPlayback);
    stopBtn.addEventListener('click', stopPlayback);
    exportBtn.addEventListener('click', exportToJSON);
    importBtn.addEventListener('click', () => importInput.click());
    importInput.addEventListener('change', handleImport);
    clearBtn.addEventListener('click', clearCurrentPhrase);
}

function startPlayback() {
    if (isPlaying) return;

    // Resume audio context if suspended (Chrome autoplay policy)
    if (audioContext.state === 'suspended') {
        audioContext.resume();
    }

    isPlaying = true;
    playBtn.disabled = true;
    stopBtn.disabled = false;

    const phrase = phrases[currentPhraseIndex];
    let currentCell = 0;

    function tick() {
        if (!isPlaying) return;

        // Play sounds for this cell
        LANES.forEach(lane => {
            if (phrase[lane][currentCell]) {
                playSound(lane);
            }
        });

        // Update playhead
        const progress = ((currentCell + 1) / TOTAL_CELLS) * 100;
        playhead.style.width = `${progress}%`;

        // Highlight current column
        highlightColumn(currentCell);

        currentCell++;

        if (currentCell >= TOTAL_CELLS) {
            // Loop or stop
            currentCell = 0;
        }

        playbackTimer = setTimeout(tick, EIGHTH_NOTE_MS);
    }

    tick();
}

function stopPlayback() {
    isPlaying = false;
    clearTimeout(playbackTimer);
    playBtn.disabled = false;
    stopBtn.disabled = true;
    playhead.style.width = '0%';
    clearHighlight();
}

function highlightColumn(index) {
    // Remove previous highlights
    clearHighlight();

    // Add highlight to current column
    LANES.forEach(lane => {
        const cell = grid.querySelector(`.lane[data-lane="${lane}"] .cell[data-index="${index}"]`);
        if (cell) {
            cell.style.outline = '2px solid #feca57';
        }
    });
}

function clearHighlight() {
    grid.querySelectorAll('.cell').forEach(cell => {
        cell.style.outline = '';
    });
}

function clearCurrentPhrase() {
    if (confirm('現在の楽節をクリアしますか？')) {
        phrases[currentPhraseIndex] = createEmptyPhrase();
        renderGrid();
    }
}

function exportToJSON() {
    // Convert to app-compatible format
    const output = {
        bpm: BPM,
        beatsPerBar: BEATS_PER_BAR,
        barsPerPhrase: BARS_PER_PHRASE,
        phrases: phrases.map((phrase, phraseIndex) => {
            const notes = [];
            const phraseStartMs = phraseIndex * BARS_PER_PHRASE * BEATS_PER_BAR * (60000 / BPM);

            LANES.forEach(lane => {
                phrase[lane].forEach((isActive, cellIndex) => {
                    if (isActive) {
                        const timeMs = phraseStartMs + (cellIndex * EIGHTH_NOTE_MS);
                        notes.push({
                            timeMs: Math.round(timeMs),
                            drumType: lane.toUpperCase()
                        });
                    }
                });
            });

            // Sort by time
            notes.sort((a, b) => a.timeMs - b.timeMs);

            return {
                phraseIndex: phraseIndex,
                notes: notes
            };
        })
    };

    // Download as JSON file
    const blob = new Blob([JSON.stringify(output, null, 2)], { type: 'application/json' });
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = 'justbeatit_pattern.json';
    a.click();
    URL.revokeObjectURL(url);
}

function handleImport(event) {
    const file = event.target.files[0];
    if (!file) return;

    const reader = new FileReader();
    reader.onload = (e) => {
        try {
            const data = JSON.parse(e.target.result);
            loadDataIntoEditor(data);
        } catch (err) {
            alert('JSONファイルの読み込みに失敗しました: ' + err.message);
        }
    };
    reader.readAsText(file);

    // Reset input so the same file can be selected again
    event.target.value = '';
}

function loadDataIntoEditor(data) {
    if (!data.phrases || !Array.isArray(data.phrases)) {
        alert('無効なエディタデータです。');
        return;
    }

    // BPMと小節数の整合性を一応確認
    if (data.barsPerPhrase !== BARS_PER_PHRASE) {
        if (!confirm(`警告: コンテンツの小節数(${data.barsPerPhrase})が現在のエディタの設定(${BARS_PER_PHRASE})と異なります。正しく表示されない可能性があります。続行しますか？`)) {
            return;
        }
    }

    // Stateのクリアと再構築
    phrases = [];

    data.phrases.forEach((phraseData) => {
        const newPhrase = createEmptyPhrase();
        const phraseOffsetMs = phraseData.phraseIndex * BARS_PER_PHRASE * BEATS_PER_BAR * (60000 / data.bpm);

        phraseData.notes.forEach(note => {
            // このフレーズ内の相対時間に変換
            const relativeTimeMs = note.timeMs - phraseOffsetMs;

            // 時間からインデックスを計算
            const cellIndex = Math.round(relativeTimeMs / EIGHTH_NOTE_MS);

            if (cellIndex >= 0 && cellIndex < TOTAL_CELLS) {
                const lane = note.drumType.toLowerCase();
                if (LANES.includes(lane)) {
                    newPhrase[lane][cellIndex] = true;
                }
            }
        });

        phrases.push(newPhrase);
    });

    if (phrases.length === 0) {
        phrases = [createEmptyPhrase()];
    }

    currentPhraseIndex = 0;
    renderGrid();
    updatePhraseInfo();
    alert('インポートが完了しました。');
}
