
import { useState, useEffect } from 'react';

const API =
  import.meta.env.VITE_API_URL || 'http://localhost:8080';

export default function App() {

  const [mode, setMode] = useState('unknown');
  const [languages, setLanguages] = useState({});
  const [text, setText] = useState('');
  const [language, setLanguage] = useState('en-US');
  const [voice, setVoice] = useState('female');
  const [loading, setLoading] = useState(false);
  const [initializing, setInitializing] = useState(true);
  const [connectionError, setConnectionError] = useState('');
  const [message, setMessage] = useState('');
  const [audioUrl, setAudioUrl] = useState('');

  // Load backend status and supported languages
  useEffect(() => {

    async function loadBackend() {

      try {

        const healthResponse = await fetch(
          `${API}/api/health`
        );

        if (!healthResponse.ok) {
          throw new Error('Backend is unavailable');
        }

        const health = await healthResponse.json();

        setMode(health.mode || 'unknown');

        const voicesResponse = await fetch(
          `${API}/api/voices`
        );

        if (!voicesResponse.ok) {
          throw new Error('Unable to load languages');
        }

        const data = await voicesResponse.json();

        if (
          !data.languages ||
          Object.keys(data.languages).length === 0
        ) {
          throw new Error('No languages available');
        }

        const supportedLanguages =
          health.mode === 'demo'
            ? { 'en-US': 'English' }
            : data.languages;

        setLanguages(supportedLanguages);

        setLanguage(
          supportedLanguages['en-US']
            ? 'en-US'
            : Object.keys(supportedLanguages)[0]
        );

      } catch (error) {

        setConnectionError(
          'Unable to connect to the backend. Refresh and try again.'
        );

      } finally {

        setInitializing(false);

      }
    }

    loadBackend();

  }, []);

  // Clear previous audio and messages
  function resetOutput() {

    setMessage('');
    setAudioUrl('');

  }

  // Reset all input fields
  function clear() {

    setText('');

    setLanguage(
      languages['en-US']
        ? 'en-US'
        : Object.keys(languages)[0] || ''
    );

    setVoice('female');
    resetOutput();

  }

  // Generate speech
  async function generate() {

    resetOutput();

    if (!text.trim()) {

      setMessage('Please enter some text.');
      return;

    }

    if (!languages[language]) {

      setMessage('Please select a supported language.');
      return;

    }

    setLoading(true);

    try {

      const response = await fetch(
        `${API}/api/tts`,
        {
          method: 'POST',

          headers: {
            'Content-Type': 'application/json'
          },

          body: JSON.stringify({
            text,
            language,
            voice
          })
        }
      );

      const data = await response.json();

      if (
        !response.ok ||
        !data.success ||
        !data.audioUrl
      ) {

        throw new Error(
          data.message || 'Speech generation failed'
        );

      }

      setAudioUrl(data.audioUrl);
      setMessage(data.message);

    } catch (error) {

      setMessage(
        error.message || 'Unable to connect'
      );

    } finally {

      setLoading(false);

    }
  }

  // Common input styling
  const field =
    'w-full border border-slate-300 rounded-xl p-3 bg-white';

  const femaleOnly =
    language === 'fr-FR' || mode === 'demo';

  const disabled =
    loading || initializing || Boolean(connectionError);

  return (

    <main className="min-h-screen bg-slate-100 p-5 sm:p-10 text-slate-900">

      <section className="max-w-2xl mx-auto bg-white rounded-2xl shadow-lg p-6 sm:p-9">

        {/* Application title */}

        <h1 className="text-3xl font-bold text-blue-900">
          Text to Speech
        </h1>

        <p className="text-slate-500 mt-2 mb-6">
          Convert your words into downloadable audio.
        </p>

        {/* Backend loading status */}

        {initializing && (

          <div className="bg-blue-50 text-blue-700 rounded-xl p-3 mb-4 text-sm">
            Connecting to speech server...
          </div>

        )}

        {/* Connection error */}

        {connectionError && (

          <div className="bg-red-50 text-red-700 rounded-xl p-3 mb-4 text-sm">
            {connectionError}
          </div>

        )}

        {/* Demo mode */}

        {mode === 'demo' && (

          <div className="bg-amber-50 border border-amber-200 rounded-xl p-3 mb-4 text-sm">

            Demo mode: prerecorded audio only.

            <button
              disabled={disabled}
              className="underline font-semibold ml-2"
              onClick={() => {
                setText('This is a demo.');
                setLanguage('en-US');
                setVoice('female');
                resetOutput();
              }}
            >
              Load demo sample
            </button>

          </div>

        )}

        {/* Text input */}

        <label
          htmlFor="text"
          className="font-semibold"
        >
          Enter your text
        </label>

        <textarea
          id="text"
          className={`${field} mt-2 h-40`}
          value={text}
          maxLength={500}
          disabled={disabled}
          placeholder="Enter or paste your text here..."
          onChange={e => {
            setText(e.target.value);
            resetOutput();
          }}
        />

        {/* Word and character counter */}

        <div className="flex justify-between text-sm text-slate-500">

          <span>
            Words: {
              text.trim()
                ? text.trim().split(/\s+/).length
                : 0
            }
          </span>

          <span>
            {text.length}/500 characters
          </span>

        </div>

        {/* Language and voice selection */}

        <div className="grid sm:grid-cols-2 gap-4 mt-6">

          <div>

            <label htmlFor="language">
              Language
            </label>

            <select
              id="language"
              className={field}
              value={language}
              disabled={disabled}
              onChange={e => {
                setLanguage(e.target.value);
                setVoice('female');
                resetOutput();
              }}
            >

              {Object.entries(languages)
                .sort((a, b) => a[1].localeCompare(b[1]))
                .map(([code, name]) => (

                  <option
                    key={code}
                    value={code}
                  >
                    {name}
                  </option>

                ))}

            </select>

          </div>

          <div>

            <label htmlFor="voice">
              Voice preference
            </label>

            <select
              id="voice"
              className={field}
              value={voice}
              disabled={disabled}
              onChange={e => {
                setVoice(e.target.value);
                resetOutput();
              }}
            >

              <option value="female">
                Female
              </option>

              {!femaleOnly && (

                <option value="male">
                  Male
                </option>

              )}

            </select>

            {femaleOnly && mode !== 'demo' && (

              <p className="text-xs text-slate-500 mt-1">
                Female voice only
              </p>

            )}

          </div>

        </div>

        {/* Action buttons */}

        <div className="flex gap-3 mt-6">

          <button
            disabled={disabled}
            onClick={generate}
            className="flex-1 bg-blue-700 hover:bg-blue-800 text-white rounded-xl p-3 disabled:opacity-50"
          >

            {loading
              ? 'Generating...'
              : 'Generate Speech'}

          </button>

          <button
            disabled={disabled}
            onClick={clear}
            className="bg-slate-200 hover:bg-slate-300 rounded-xl px-6 disabled:opacity-50"
          >
            Clear
          </button>

        </div>

        {/* Success or error message */}

        {message && (

          <p
            role="status"
            className={`mt-4 ${
              audioUrl
                ? 'text-green-700'
                : 'text-red-700'
            }`}
          >
            {message}
          </p>

        )}

        {/* Audio player and download */}

        {audioUrl && (

          <div className="mt-6">

            <h2 className="font-semibold mb-3">

              {mode === 'demo'
                ? 'Demo audio'
                : 'Generated audio'}

            </h2>

            <audio
              controls
              src={audioUrl}
              className="w-full"
            />

            <a
              href={audioUrl}
              download={`speech-${language}.mp3`}
              className="block mt-4 bg-green-700 hover:bg-green-800 text-white text-center rounded-xl p-3"
            >
              Download MP3
            </a>

          </div>

        )}

      </section>

    </main>

  );
}
