import { useState } from 'react'

const API_BASE = 'http://localhost:8080/api/configurations'

export default function App() {
    // const[configId , setConfigId] // configId, asa se va numi variabila gen, si langa
    //este functia cu care o setez.

  const [configId, setConfigId] = useState('1')
  const [values, setValues] = useState('15,20,3,12,30')
  const [message, setMessage] = useState('')
  const [isError, setIsError] = useState(false)
  const [loading, setLoading] = useState(false)


    // aici ai efectiv functia care trimite codul !!!

  const submit = async (e) => {

    e.preventDefault()
    setLoading(true)
    setMessage('')

    try { // await fetch = asta face apelul ${API_BASE}/${configId}
      const response = await fetch(`${API_BASE}/${configId}`, {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ n: 5, values }), // produce un JSON deci !!!
      })

      const data = await response.json()
      if (!response.ok) {

        setIsError(true)
        setMessage(data.error || 'Eroare la actualizare.')

      } else {

        setIsError(false)
        setMessage(`Configuratie actualizata (id=${data.id}): ${data.valuesText}`)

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
      <p>Actualizare configuratie joc (5 pozitii, valori separate prin virgula).</p>
      <form onSubmit={submit}>
        <label htmlFor="configId">ID configuratie</label>
        <input
          id="configId"
          type="number"
          min="1"
          value={configId}
          onChange={(e) => setConfigId(e.target.value)}
          required
        />
        <label htmlFor="values">Valori pozitii (lei)</label>
        <input
          id="values"
          value={values}
          onChange={(e) => setValues(e.target.value)}
          placeholder="15,20,3,12,30"
          required
        />
        <button type="submit" disabled={loading}>
          {loading ? 'Se actualizeaza...' : 'Actualizeaza configuratie'}
        </button>
      </form>
      {message && <div className={`message ${isError ? 'err' : 'ok'}`}>{message}</div>}
    </div>
  )
}
