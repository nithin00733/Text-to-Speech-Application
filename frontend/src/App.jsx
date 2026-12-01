import {useState,useEffect} from 'react';
const languages={'en-US':'English','hi-IN':'Hindi','ta-IN':'Tamil','gu-IN':'Gujarati','mr-IN':'Marathi','es-ES':'Spanish','fr-FR':'French','de-DE':'German'};
const API=import.meta.env.VITE_API_URL || 'http://localhost:8080';
export default function App(){
 const [mode,setMode]=useState('unknown');
 useEffect(()=>{fetch(`${API}/api/health`).then(r=>r.json()).then(d=>setMode(d.mode || 'unknown')).catch(()=>setMode('unknown'));},[]);
 const [text,setText]=useState('');
 const [language,setLanguage]=useState('en-US');
 const [voice,setVoice]=useState('female');
 const [loading,setLoading]=useState(false);
 const [message,setMessage]=useState('');
 const [audioUrl,setAudioUrl]=useState('');
 function resetOutput(){setMessage('');setAudioUrl('');}
 function clear(){setText('');setLanguage('en-US');setVoice('female');resetOutput();}
 async function generate(){
  resetOutput();
  if(!text.trim()){setMessage('Please enter some text.');return;}
  setLoading(true);
  try{
   const response=await fetch(`${API}/api/tts`,{method:'POST',headers:{'Content-Type':'application/json'},body:JSON.stringify({text,language,voice})});
   const data=await response.json();
   if(!response.ok || !data.success || !data.audioUrl) throw new Error(data.message || 'Generation failed');
   setAudioUrl(data.audioUrl);setMessage(data.message);
  }catch(error){setMessage(error.message || 'Unable to connect');}finally{setLoading(false);}
 }
 const field='w-full border border-slate-300 rounded-xl p-3 bg-white';
 return <main className="min-h-screen bg-slate-100 p-5 sm:p-10 text-slate-900"><section className="max-w-2xl mx-auto bg-white rounded-2xl shadow-lg p-6 sm:p-9">
 <h1 className="text-3xl font-bold text-blue-900">Text to Speech</h1><p className="text-slate-500 mt-2 mb-6">Convert your words into downloadable audio.</p>
 {mode==='demo'&&<div className="bg-amber-50 border border-amber-200 rounded-xl p-3 mb-4 text-sm">Demo mode: prerecorded audio only. <button disabled={loading} className="underline font-semibold" onClick={()=>{setText('This is a demo.');setLanguage('en-US');setVoice('female');resetOutput();}}>Load demo sample</button></div>}
 <label htmlFor="text" className="font-semibold">Enter your text</label><textarea id="text" className={`${field} mt-2 h-40`} value={text} maxLength={500} disabled={loading} onChange={e=>{setText(e.target.value);resetOutput();}} placeholder="Enter or paste your text here..."/>
 <div className="flex justify-between text-sm text-slate-500"><span>Words: {text.trim()?text.trim().split(/\s+/).length:0}</span><span>{text.length}/500 characters</span></div>
 <div className="grid sm:grid-cols-2 gap-4 mt-6"><div><label htmlFor="language">Language</label><select id="language" className={field} value={language} disabled={loading} onChange={e=>{setLanguage(e.target.value);resetOutput();}}>{Object.entries(languages).map(([code,name])=><option key={code} value={code}>{name}</option>)}</select></div><div><label htmlFor="voice">Voice preference</label><select id="voice" className={field} value={voice} disabled={loading} onChange={e=>{setVoice(e.target.value);resetOutput();}}><option value="female">Female</option><option value="male">Male</option></select></div></div>
 <div className="flex gap-3 mt-6"><button disabled={loading} onClick={generate} className="flex-1 bg-blue-700 text-white rounded-xl p-3 disabled:opacity-50">{loading?'Generating...':'Generate Speech'}</button><button disabled={loading} onClick={clear} className="bg-slate-200 rounded-xl px-6 disabled:opacity-50">Clear</button></div>
 {message&&<p role="status" className={`mt-4 ${audioUrl?'text-green-700':'text-red-700'}`}>{message}</p>}
 {audioUrl&&<div className="mt-6"><h2 className="font-semibold mb-3">{mode==='demo'?'Demo audio':'Generated audio'}</h2><audio controls src={audioUrl} className="w-full"/><a href={audioUrl} download="speech.mp3" className="block mt-4 bg-green-700 text-white text-center rounded-xl p-3">Download MP3</a></div>}
 </section></main>;
}
