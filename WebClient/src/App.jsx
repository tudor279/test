import { useState } from 'react'

const API_URL = 'http://localhost:8080/api/configurations'

export default function App() {
  const [values, setValues] = useState('15,20,3,12,30')
  const [message, setMessage] = useState('')
  const [isError, setIsError] = useState(false)
  const [loading, setLoading] = useState(false)

  const submit = async (e) => {
    e.preventDefault()
    setLoading(true)
    setMessage('')
    try { // e mult mai bine cu variabila STATICA din asta.
      const response = await fetch(API_URL, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ n: 5, values }),
      })
      const data = await response.json()
      if (!response.ok) {
        setIsError(true)
        setMessage(data.error || 'Eroare la salvare.')
      } else {
        setIsError(false)
        setMessage(`Configuratie salvata (id=${data.id}): ${data.valuesText}`)
      }
    } catch (err) {
      setIsError(true)
      setMessage('Nu pot contacta serverul REST (8080).')
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="container">
      <h1>MutariMPP</h1>
      <p>Adaugare configuratie joc (5 pozitii, valori separate prin virgula).</p>
      <form onSubmit={submit}>
        <label htmlFor="values">Valori pozitii (lei)</label>
        <input
          id="values"
          value={values}
          onChange={(e) => setValues(e.target.value)}
          placeholder="15,20,3,12,30"
          required
        />
        <button type="submit" disabled={loading}>
          {loading ? 'Se salveaza...' : 'Salveaza configuratie'}
        </button>
      </form>
      {message && <div className={`message ${isError ? 'err' : 'ok'}`}>{message}</div>}
    </div>
  )
}
