import { ConfigProvider } from 'antd'
import { useEffect } from 'react'
import { Route, Routes } from 'react-router-dom'
import Landing from './pages/Landing'
import Login from './pages/Login'
import Register from './pages/Register'
import PublicNotebooks from './pages/PublicNotebooks'
import MyNotebooks from './pages/MyNotebooks'
import NotebookDetailPage from './pages/NotebookDetail'
import Account from './pages/Account'
import './App.css'
import { useAuthStore } from './store/auth'
import GlobalNav from './components/GlobalNav'

const theme = {
  token: {
    fontFamily: "'Space Grotesk', 'Work Sans', sans-serif",
    colorPrimary: '#e07a2f',
    colorInfo: '#1b7f6b',
    colorSuccess: '#198f6a',
    colorWarning: '#f1b14a',
    colorError: '#d6584b',
    borderRadius: 16,
    colorBgContainer: 'rgba(255, 255, 255, 0.85)',
    colorBgLayout: 'transparent',
  },
  components: {
    Button: {
      controlHeight: 44,
      fontWeight: 600,
    },
    Card: {
      borderRadiusLG: 20,
    },
  },
}

export default function App() {
  const hydrate = useAuthStore((state) => state.hydrate)

  useEffect(() => {
    hydrate()
  }, [hydrate])

  return (
    <ConfigProvider theme={theme}>
      <div className="app">
        <GlobalNav />
        <Routes>
          <Route path="/" element={<Landing />} />
          <Route path="/login" element={<Login />} />
          <Route path="/register" element={<Register />} />
          <Route path="/public" element={<PublicNotebooks />} />
          <Route path="/notebooks" element={<MyNotebooks />} />
          <Route path="/notebooks/:id" element={<NotebookDetailPage />} />
          <Route path="/account" element={<Account />} />
        </Routes>
      </div>
    </ConfigProvider>
  )
}
