import React, { useState, useEffect, useRef } from 'react'
import { useParams, useNavigate } from 'react-router-dom'
import { Layout, Card, Tabs, Button, message, Space, Typography, List, Tag, Modal, Form, Input, InputNumber, Select } from 'antd'
import { ArrowLeftOutlined, AudioOutlined, StopOutlined, DollarOutlined } from '@ant-design/icons'
import api from '../utils/api'
import MapComponent from '../components/MapComponent'
import SpeechInput from '../components/SpeechInput'

const { Header, Content } = Layout
const { Title, Text, Paragraph } = Typography
const { TabPane } = Tabs

const TravelPlanDetail = () => {
  const { id } = useParams()
  const navigate = useNavigate()
  const [plan, setPlan] = useState(null)
  const [expenses, setExpenses] = useState([])
  const [statistics, setStatistics] = useState(null)
  const [loading, setLoading] = useState(false)
  const [expenseModalVisible, setExpenseModalVisible] = useState(false)
  const [form] = Form.useForm()

  useEffect(() => {
    loadPlan()
    loadExpenses()
  }, [id])

  const loadPlan = async () => {
    setLoading(true)
    try {
      const data = await api.get(`/travel-plans/${id}`)
      setPlan(data)
    } catch (error) {
      message.error('加载旅行计划失败')
    } finally {
      setLoading(false)
    }
  }

  const loadExpenses = async () => {
    try {
      const expensesData = await api.get(`/expenses/${id}`)
      setExpenses(expensesData)
      
      const stats = await api.get(`/expenses/${id}/statistics`)
      setStatistics(stats)
    } catch (error) {
      console.error('加载费用失败', error)
    }
  }

  const handleAddExpense = async (values) => {
    try {
      await api.post(`/expenses/${id}`, values)
      message.success('费用记录添加成功')
      setExpenseModalVisible(false)
      form.resetFields()
      loadExpenses()
    } catch (error) {
      message.error('添加失败')
    }
  }

  const handleSpeechResult = async (text) => {
    // 解析语音输入，尝试提取费用信息
    // 例如："今天在餐厅花了200元"
    const expenseMatch = text.match(/(\d+(?:\.\d+)?)\s*元/)
    if (expenseMatch) {
      const amount = parseFloat(expenseMatch[1])
      form.setFieldsValue({ amount })
      setExpenseModalVisible(true)
      message.info('检测到费用信息，请完善其他信息')
    } else {
      // 可以用于更新行程偏好或其他操作
      message.info('语音输入：' + text)
    }
  }

  if (!plan) {
    return <div>加载中...</div>
  }

  const itinerary = plan.dailyItinerary || []
  const accommodations = plan.accommodations || []
  const restaurants = plan.restaurants || []
  const budgetBreakdown = plan.budgetBreakdown || {}

  return (
    <Layout style={{ minHeight: '100vh' }}>
      <Header style={{ 
        background: '#fff', 
        padding: '0 24px', 
        display: 'flex', 
        alignItems: 'center',
        boxShadow: '0 2px 8px rgba(0,0,0,0.1)'
      }}>
        <Space>
          <Button icon={<ArrowLeftOutlined />} onClick={() => navigate('/dashboard')}>
            返回
          </Button>
          <Title level={4} style={{ margin: 0 }}>{plan.title || plan.destination}</Title>
        </Space>
      </Header>
      <Content style={{ padding: '24px', background: '#f0f2f5' }}>
        <div style={{ display: 'flex', gap: '24px', height: 'calc(100vh - 120px)' }}>
          {/* 左侧：地图 */}
          <Card 
            title="地图导航" 
            style={{ flex: 1, minWidth: 400 }}
            extra={<SpeechInput onResult={handleSpeechResult} />}
          >
            <MapComponent 
              destination={plan.destination}
              itinerary={itinerary}
              height="600px"
            />
          </Card>

          {/* 右侧：行程详情 */}
          <div style={{ width: 500, display: 'flex', flexDirection: 'column', gap: '16px' }}>
            <Card title="行程概览">
              <Space direction="vertical" style={{ width: '100%' }}>
                <Text><strong>目的地：</strong>{plan.destination}</Text>
                {plan.duration && <Text><strong>天数：</strong>{plan.duration}天</Text>}
                {plan.budget && <Text><strong>预算：</strong>¥{plan.budget}</Text>}
                {plan.travelers && <Text><strong>同行人数：</strong>{plan.travelers}人</Text>}
              </Space>
            </Card>

            <Card>
              <Tabs defaultActiveKey="itinerary">
                <TabPane tab="每日行程" key="itinerary">
                  {itinerary.length > 0 ? (
                    <List
                      dataSource={itinerary}
                      renderItem={(day) => (
                        <List.Item>
                          <div style={{ width: '100%' }}>
                            <Title level={5}>第{day.day}天 {day.date}</Title>
                            {day.activities && day.activities.map((activity, idx) => (
                              <div key={idx} style={{ marginTop: 8, padding: 8, background: '#f5f5f5', borderRadius: 4 }}>
                                <Space>
                                  <Tag color="blue">{activity.time}</Tag>
                                  <Text strong>{activity.location}</Text>
                                  {activity.cost && <Text type="secondary">¥{activity.cost}</Text>}
                                </Space>
                                <div style={{ marginTop: 4 }}>
                                  <Text>{activity.activity}</Text>
                                </div>
                              </div>
                            ))}
                          </div>
                        </List.Item>
                      )}
                    />
                  ) : (
                    <Paragraph>暂无详细行程，AI正在生成中...</Paragraph>
                  )}
                </TabPane>

                <TabPane tab="住宿推荐" key="accommodations">
                  {accommodations.length > 0 ? (
                    <List
                      dataSource={accommodations}
                      renderItem={(item) => (
                        <List.Item>
                          <div>
                            <Text strong>{item.name}</Text>
                            <div style={{ marginTop: 4 }}>
                              <Text type="secondary">{item.location}</Text>
                              {item.priceRange && <Text> | {item.priceRange}</Text>}
                            </div>
                            {item.recommendation && (
                              <div style={{ marginTop: 4 }}>
                                <Text>{item.recommendation}</Text>
                              </div>
                            )}
                          </div>
                        </List.Item>
                      )}
                    />
                  ) : (
                    <Paragraph>暂无住宿推荐</Paragraph>
                  )}
                </TabPane>

                <TabPane tab="餐厅推荐" key="restaurants">
                  {restaurants.length > 0 ? (
                    <List
                      dataSource={restaurants}
                      renderItem={(item) => (
                        <List.Item>
                          <div>
                            <Text strong>{item.name}</Text>
                            <div style={{ marginTop: 4 }}>
                              <Tag>{item.cuisine}</Tag>
                              {item.priceRange && <Text> | {item.priceRange}</Text>}
                            </div>
                            {item.recommendation && (
                              <div style={{ marginTop: 4 }}>
                                <Text>{item.recommendation}</Text>
                              </div>
                            )}
                          </div>
                        </List.Item>
                      )}
                    />
                  ) : (
                    <Paragraph>暂无餐厅推荐</Paragraph>
                  )}
                </TabPane>

                <TabPane 
                  tab={
                    <span>
                      <DollarOutlined /> 费用管理
                      {statistics && (
                        <Tag color="red" style={{ marginLeft: 8 }}>
                          总计: ¥{statistics.total?.toFixed(2)}
                        </Tag>
                      )}
                    </span>
                  } 
                  key="expenses"
                >
                  <Button 
                    type="primary" 
                    block 
                    style={{ marginBottom: 16 }}
                    onClick={() => setExpenseModalVisible(true)}
                  >
                    添加费用记录
                  </Button>

                  {statistics && (
                    <Card size="small" style={{ marginBottom: 16 }}>
                      <Title level={5}>预算统计</Title>
                      {Object.entries(statistics.byCategory || {}).map(([category, amount]) => (
                        <div key={category} style={{ display: 'flex', justifyContent: 'space-between', marginTop: 8 }}>
                          <Text>{category}</Text>
                          <Text strong>¥{amount.toFixed(2)}</Text>
                        </div>
                      ))}
                    </Card>
                  )}

                  <List
                    dataSource={expenses}
                    renderItem={(expense) => (
                      <List.Item>
                        <div style={{ width: '100%' }}>
                          <Space>
                            <Tag color="blue">{expense.category}</Tag>
                            <Text strong>¥{expense.amount}</Text>
                          </Space>
                          <div style={{ marginTop: 4 }}>
                            <Text type="secondary">{expense.description}</Text>
                          </div>
                        </div>
                      </List.Item>
                    )}
                  />
                </TabPane>
              </Tabs>
            </Card>
          </div>
        </div>

        <Modal
          title="添加费用记录"
          open={expenseModalVisible}
          onCancel={() => {
            setExpenseModalVisible(false)
            form.resetFields()
          }}
          footer={null}
        >
          <Form
            form={form}
            layout="vertical"
            onFinish={handleAddExpense}
          >
            <Form.Item
              name="category"
              label="费用类别"
              rules={[{ required: true }]}
            >
              <Select>
                <Select.Option value="交通">交通</Select.Option>
                <Select.Option value="住宿">住宿</Select.Option>
                <Select.Option value="餐饮">餐饮</Select.Option>
                <Select.Option value="景点">景点</Select.Option>
                <Select.Option value="购物">购物</Select.Option>
                <Select.Option value="其他">其他</Select.Option>
              </Select>
            </Form.Item>

            <Form.Item
              name="description"
              label="描述"
            >
              <Input.TextArea rows={2} placeholder="费用描述" />
            </Form.Item>

            <Form.Item
              name="amount"
              label="金额"
              rules={[{ required: true, message: '请输入金额' }]}
            >
              <InputNumber min={0} placeholder="金额" style={{ width: '100%' }} />
            </Form.Item>

            <Form.Item>
              <Button type="primary" htmlType="submit" block>
                添加
              </Button>
            </Form.Item>
          </Form>
        </Modal>
      </Content>
    </Layout>
  )
}

export default TravelPlanDetail

