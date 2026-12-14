const API_BASE_URL = 'http://localhost:8080/api'

async function request(endpoint, options = {}) {
  const response = await fetch(`${API_BASE_URL}${endpoint}`, {
    headers: {
      'Content-Type': 'application/json',
      ...options.headers,
    },
    ...options,
  })

  const data = await response.json().catch(() => ({}))

  if (!response.ok) {
    throw new Error(data.message || data.error || `Request failed: ${response.status}`)
  }

  return data
}

export const registerPlayer = (username) =>
  request('/players', {
    method: 'POST',
    body: JSON.stringify({ username }),
  })

export const createRoom = (username) =>
  request('/rooms', {
    method: 'POST',
    body: JSON.stringify({
      hostUsername: username,
      maxPlayers: 4,
    }),
  })

export const joinRoom = (roomCode, playerId) =>
  request(`/rooms/${encodeURIComponent(roomCode)}/join/${playerId}`, {
    method: 'POST',
  })
export const getRoomPlayers = (roomCode) =>
  request(`/rooms/${encodeURIComponent(roomCode)}/players`)

export const startRace = (roomCode, username) =>
  request(
    `/rooms/${encodeURIComponent(roomCode)}/start?username=${encodeURIComponent(username)}`,
    { method: 'POST' }
  )


export const getRoom = (roomCode) =>
  request(`/rooms/${encodeURIComponent(roomCode)}`)
