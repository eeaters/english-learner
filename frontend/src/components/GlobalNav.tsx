import { Button, Tooltip } from 'antd'
import { HomeOutlined, UserOutlined } from '@ant-design/icons'
import { useNavigate } from 'react-router-dom'
import { useAuthStore } from '../store/auth'

export default function GlobalNav() {
  const navigate = useNavigate()
  const accessToken = useAuthStore((state) => state.accessToken)

  return (
    <div className="global-nav">
      <Tooltip title="回到首页">
        <Button
          aria-label="回到首页"
          className="global-nav__icon"
          shape="circle"
          icon={<HomeOutlined />}
          onClick={() => navigate('/')}
        />
      </Tooltip>
      {accessToken ? (
        <Tooltip title="个人中心">
          <Button
            aria-label="打开个人中心"
            className="global-nav__icon"
            shape="circle"
            icon={<UserOutlined />}
            onClick={() => navigate('/account')}
          />
        </Tooltip>
      ) : (
        <div className="global-nav__auth">
          <Button className="global-nav__text" onClick={() => navigate('/login')}>
            登录
          </Button>
          <Button type="primary" className="global-nav__cta" onClick={() => navigate('/register')}>
            注册
          </Button>
        </div>
      )}
    </div>
  )
}
