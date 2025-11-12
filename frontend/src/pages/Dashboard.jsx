import React, { useState, useEffect } from 'react'
import { Layout, Card, Button, List, Typography, Space, Modal, Form, Input, InputNumber, DatePicker, message, Empty, Popconfirm } from 'antd'
import { PlusOutlined, CalendarOutlined, DollarOutlined, UserOutlined, LogoutOutlined } from '@ant-design/icons'
import { useNavigate } from 'react-router-dom'
import api from '../utils/api'
import { removeToken, getUser } from '../utils/auth'

const { Header, Content } = Layout
const { Title, Text } = Typography

const Dashboard = () => {
  const [plans, setPlans] = useState([])
  const [loading, setLoading] = useState(false)
  const [modalVisible, setModalVisible] = useState(false)
  const [form] = Form.useForm()
  const navigate = useNavigate()
  const user = getUser()

  useEffect(() => {
    loadPlans()
  }, [])

  const loadPlans = async () => {
    setLoading(true)
    try {
      const data = await api.get('/travel-plans')
      setPlans(data)
    } catch (error) {
      message.error('加载旅行计划失败')
    } finally {
      setLoading(false)
    }
  }

  const handleCreatePlan = async (values) => {
    try {
      const planData = {
        ...values,
        startDate: values.startDate ? values.startDate.format('YYYY-MM-DD') : null,
        endDate: values.endDate ? values.endDate.format('YYYY-MM-DD') : null,
      }
      await api.post('/travel-plans', planData)
      message.success('旅行计划创建成功，正在生成详细行程...')
      setModalVisible(false)
      form.resetFields()
      loadPlans()
    } catch (error) {
      message.error(error.response?.data?.message || '创建失败')
    }
  }

  const handleDeletePlan = async (id) => {
    try {
      await api.delete(`/travel-plans/${id}`)
      message.success('旅行计划已删除')
      loadPlans()
    } catch (error) {
      message.error(error.response?.data?.error || '删除失败')
    }
  }

  const handleLogout = () => {
    removeToken()
    navigate('/login')
  }

  return (
    <Layout style={{ minHeight: '100vh' }}>
      <Header style={{ 
        background: '#fff', 
        padding: '0 24px', 
        display: 'flex', 
        justifyContent: 'space-between',
        alignItems: 'center',
        boxShadow: '0 2px 8px rgba(0,0,0,0.1)'
      }}>
        <Title level={3} style={{ margin: 0 }}>AI旅行规划师</Title>
        <Space>
          <Text>欢迎，{user?.username || user?.email}</Text>
          <Button icon={<LogoutOutlined />} onClick={handleLogout}>退出</Button>
        </Space>
      </Header>
      <Content style={{ padding: '24px', background: '#f0f2f5' }}>
        <Card 
          title="我的旅行计划" 
          extra={
            <Button 
              type="primary" 
              icon={<PlusOutlined />} 
              onClick={() => setModalVisible(true)}
            >
              新建计划
            </Button>
          }
        >
          {plans.length === 0 ? (
            <Empty description="还没有旅行计划，点击上方按钮创建一个吧！" />
          ) : (
            <List
              loading={loading}
              dataSource={plans}
              renderItem={(plan) => (
                <List.Item
                  style={{ 
                    cursor: 'pointer',
                    background: '#fff',
                    marginBottom: 12,
                    borderRadius: 8,
                    padding: '16px',
                    boxShadow: '0 2px 4px rgba(0,0,0,0.1)'
                  }}
                  onClick={() => navigate(`/plan/${plan.id}`)}
                  actions={[
                    <Popconfirm
                      key="delete"
                      title="删除旅行计划"
                      description="确定要删除该旅行计划吗？"
                      okText="删除"
                      cancelText="取消"
                      onConfirm={(e) => {
                        e?.stopPropagation()
                        handleDeletePlan(plan.id)
                      }}
                      onCancel={(e) => e?.stopPropagation()}
                    >
                      <Button
                        type="text"
                        danger
                        onClick={(e) => e.stopPropagation()}
                      >
                        删除
                      </Button>
                    </Popconfirm>
                  ]}
                >
                  <List.Item.Meta
                    title={plan.title || plan.destination}
                    description={
                      <Space>
                        <Text><CalendarOutlined /> {plan.duration}天</Text>
                        {plan.budget && <Text><DollarOutlined /> 预算: ¥{plan.budget}</Text>}
                        {plan.travelers && <Text><UserOutlined /> {plan.travelers}人</Text>}
                      </Space>
                    }
                  />
                </List.Item>
              )}
            />
          )}
        </Card>

        <Modal
          title="创建旅行计划"
          open={modalVisible}
          onCancel={() => {
            setModalVisible(false)
            form.resetFields()
          }}
          footer={null}
          width={600}
        >
          <Form
            form={form}
            layout="vertical"
            onFinish={handleCreatePlan}
          >
            <Form.Item
              name="destination"
              label="目的地"
              rules={[{ required: true, message: '请输入目的地' }]}
            >
              <Input placeholder="例如：日本东京" />
            </Form.Item>

            <Form.Item
              name="title"
              label="计划标题（可选）"
            >
              <Input placeholder="例如：2024年春节日本之旅" />
            </Form.Item>

            <Form.Item
              name="duration"
              label="旅行天数"
            >
              <InputNumber min={1} max={365} placeholder="天数" style={{ width: '100%' }} />
            </Form.Item>

            <Form.Item
              name="startDate"
              label="开始日期"
            >
              <DatePicker style={{ width: '100%' }} />
            </Form.Item>

            <Form.Item
              name="endDate"
              label="结束日期"
            >
              <DatePicker style={{ width: '100%' }} />
            </Form.Item>

            <Form.Item
              name="budget"
              label="预算（元）"
            >
              <InputNumber min={0} placeholder="预算金额" style={{ width: '100%' }} />
            </Form.Item>

            <Form.Item
              name="travelers"
              label="同行人数"
            >
              <InputNumber min={1} placeholder="人数" style={{ width: '100%' }} />
            </Form.Item>

            <Form.Item
              name="preferences"
              label="旅行偏好"
            >
              <Input.TextArea 
                rows={4} 
                placeholder="例如：喜欢美食和动漫，带孩子，希望体验当地文化"
              />
            </Form.Item>

            <Form.Item>
              <Button type="primary" htmlType="submit" block>
                生成AI行程计划
              </Button>
            </Form.Item>
          </Form>
        </Modal>
      </Content>
    </Layout>
  )
}

export default Dashboard

