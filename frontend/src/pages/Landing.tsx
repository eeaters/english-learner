import { Button, Tag, Typography } from 'antd'
import {
  ArrowRightOutlined,
  BookOutlined,
  LineChartOutlined,
  SoundOutlined,
} from '@ant-design/icons'
import { motion } from 'framer-motion'
import { Link, useNavigate } from 'react-router-dom'
import { useAuthStore } from '../store/auth'

const { Title, Paragraph, Text } = Typography

const features = [
  {
    icon: <BookOutlined />,
    title: '以笔记本为核心的学习',
    description:
      '上传一份文档，自动生成章节、学习句子与练习。',
  },
  {
    icon: <SoundOutlined />,
    title: '两种练习模式',
    description:
      '中译英与听力填空，交替训练更稳。',
  },
  {
    icon: <LineChartOutlined />,
    title: '更有人感的进度',
    description:
      '记录完成度、连贯练习与难度变化。',
  },
]

const steps = [
  {
    title: '创建笔记本',
    description: '通过邀请码注册后上传一份专注的文档。',
  },
  {
    title: '交给 AI 拆解',
    description: '生成章节、摘要与句子级练习。',
  },
  {
    title: '每天练一会',
    description: '短时练习，把阅读变成可量化的进步。',
  },
]

const containerVariants = {
  hidden: { opacity: 0 },
  show: {
    opacity: 1,
    transition: {
      staggerChildren: 0.12,
    },
  },
}

const itemVariants = {
  hidden: { opacity: 0, y: 18 },
  show: {
    opacity: 1,
    y: 0,
    transition: {
      duration: 0.6,
      ease: [0.16, 1, 0.3, 1],
    },
  },
}

export default function Landing() {
  const navigate = useNavigate()
  const accessToken = useAuthStore((state) => state.accessToken)
  const isLoggedIn = Boolean(accessToken)

  return (
    <div className="landing">
      <div className="landing__glow landing__glow--one" />
      <div className="landing__glow landing__glow--two" />

      <header className="landing__nav">
        <Link className="landing__brand" to="/">
          EnglishNoteBook
        </Link>
        <nav className="landing__links">
          <Link to="/public">公开笔记本</Link>
          {isLoggedIn ? <Link to="/notebooks">我的笔记本</Link> : null}
        </nav>
      </header>

      <main className="landing__hero">
        <motion.div
          className="hero__content"
          variants={containerVariants}
          initial="hidden"
          animate="show"
        >
          <motion.div variants={itemVariants}>
            <Tag className="hero__tag">内测邀请制</Tag>
          </motion.div>
          <motion.div variants={itemVariants}>
            <Title className="hero__title">
              把笔记本变成可持续的英语练习。
            </Title>
          </motion.div>
          <motion.div variants={itemVariants}>
            <Paragraph className="hero__subtitle">
              EnglishNoteBook 将 PDF 转成章节式课程与每日练习。保持一个
              聚焦笔记本，跟着节奏稳步提升。
            </Paragraph>
          </motion.div>
          <motion.div className="hero__actions" variants={itemVariants}>
            {isLoggedIn ? (
              <>
                <Button
                  type="primary"
                  size="large"
                  icon={<ArrowRightOutlined />}
                  onClick={() => navigate('/notebooks')}
                >
                  进入我的笔记本
                </Button>
                <Button size="large" className="hero__ghost" onClick={() => navigate('/public')}>
                  浏览公开笔记本
                </Button>
              </>
            ) : (
              <>
                <Button
                  type="primary"
                  size="large"
                  icon={<ArrowRightOutlined />}
                  onClick={() => navigate('/register')}
                >
                  申请邀请码
                </Button>
                <Button size="large" className="hero__ghost" onClick={() => navigate('/public')}>
                  浏览公开笔记本
                </Button>
              </>
            )}
          </motion.div>
          <motion.div className="hero__meta" variants={itemVariants}>
            <Text>适合稳步学习者。每次练习 10-20 题。</Text>
          </motion.div>
        </motion.div>

        <motion.div
          className="hero__panel"
          initial={{ opacity: 0, y: 24 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ duration: 0.7, ease: [0.16, 1, 0.3, 1] }}
        >
          <div className="panel__card">
            <div className="panel__header">
              <span>笔记本：雨天随笔</span>
              <span className="panel__pill">处理中</span>
            </div>
            <div className="panel__stats">
              <div>
                <p>章节</p>
                <strong>8</strong>
              </div>
              <div>
                <p>句子</p>
                <strong>64</strong>
              </div>
              <div>
                <p>难度</p>
                <strong>2 / 5</strong>
              </div>
            </div>
            <div className="panel__progress">
              <span>AI 分析</span>
              <div className="progress__track">
                <div className="progress__fill" />
              </div>
              <Text className="progress__text">已完成 12 / 20 步</Text>
            </div>
          </div>
          <div className="panel__card panel__card--alt">
            <div className="panel__header">
              <span>今日</span>
              <span className="panel__pill panel__pill--success">可以开始</span>
            </div>
            <div className="panel__today">
              <div>
                <p>模式</p>
                <strong>CN -&gt; EN</strong>
              </div>
              <div>
                <p>题数</p>
                <strong>15</strong>
              </div>
            </div>
            <div className="panel__score">
              <span>上次得分</span>
              <strong>92%</strong>
            </div>
          </div>
        </motion.div>
      </main>

      <section className="landing__section">
        <div className="section__title">
          <Title level={2}>为什么更好用</Title>
          <Paragraph>
            流程足够专注：一个笔记本、一段内容、一步一步练习。
            其余交给系统安排。
          </Paragraph>
        </div>
        <div className="feature__grid">
          {features.map((feature) => (
            <motion.div
              key={feature.title}
              className="feature__card"
              variants={itemVariants}
              initial="hidden"
              whileInView="show"
              viewport={{ once: true }}
            >
              <div className="feature__icon">{feature.icon}</div>
              <Title level={4}>{feature.title}</Title>
              <Paragraph>{feature.description}</Paragraph>
            </motion.div>
          ))}
        </div>
      </section>

      <section className="landing__section landing__section--flow">
        <div className="section__title">
          <Title level={2}>更轻松的学习闭环</Title>
          <Paragraph>
            每个笔记本都会变成带 checkpoints 的课程，几分钟即可完成一次练习。
          </Paragraph>
        </div>
        <div className="flow__steps">
          {steps.map((step, index) => (
            <motion.div
              key={step.title}
              className="flow__card"
              variants={itemVariants}
              initial="hidden"
              whileInView="show"
              viewport={{ once: true }}
            >
              <span className="flow__index">0{index + 1}</span>
              <Title level={4}>{step.title}</Title>
              <Paragraph>{step.description}</Paragraph>
            </motion.div>
          ))}
        </div>
      </section>

      <section className="landing__cta">
        <div>
          <Title level={2}>准备开始你的第一个笔记本？</Title>
          <Paragraph>
            申请邀请码，或先看看公开笔记本的章节效果。
          </Paragraph>
        </div>
        <div className="cta__actions">
          {isLoggedIn ? (
            <>
              <Button type="primary" size="large" onClick={() => navigate('/notebooks')}>
                打开我的笔记本
              </Button>
              <Button size="large" className="hero__ghost" onClick={() => navigate('/public')}>
                浏览公开
              </Button>
            </>
          ) : (
            <>
              <Button type="primary" size="large" onClick={() => navigate('/register')}>
                申请邀请码
              </Button>
              <Button size="large" className="hero__ghost" onClick={() => navigate('/public')}>
                浏览公开
              </Button>
            </>
          )}
        </div>
      </section>

      <footer className="landing__footer">
        <Text>EnglishNoteBook LLM - 私有内测</Text>
      </footer>
    </div>
  )
}
