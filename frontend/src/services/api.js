import axios from 'axios'

const api = axios.create({
    withCredentials: true,
    xsrfCookieName: null
})

api.interceptors.request.use(async config => {
    const method = config.method?.toLowerCase()

    if (['post', 'put', 'delete', 'patch'].includes(method)) {
        const { data } = await axios.get('/api/auth/csrf', {
            withCredentials: true
        })

        config.headers[data.headerName] = data.token
    }

    return config
})

export default api