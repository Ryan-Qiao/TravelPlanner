import React, { useState, useEffect, useRef } from 'react'
import { Button, message } from 'antd'
import { AudioOutlined, StopOutlined } from '@ant-design/icons'

const SpeechInput = ({ onResult }) => {
  const [isRecording, setIsRecording] = useState(false)
  const [ws, setWs] = useState(null)
  const mediaRecorderRef = useRef(null)
  const audioContextRef = useRef(null)

  useEffect(() => {
    return () => {
      if (ws) {
        ws.close()
      }
      if (mediaRecorderRef.current) {
        mediaRecorderRef.current.stop()
      }
    }
  }, [ws])

  const startRecording = async () => {
    try {
      // 获取语音识别配置
      const configRes = await fetch('/api/speech/config')
      const config = await configRes.json()

      if (!config.webSocketUrl) {
        message.error('语音服务未配置')
        return
      }

      // 建立WebSocket连接（实际实现需要根据科大讯飞WebSocket协议）
      // 这里提供一个简化的实现示例
      const websocket = new WebSocket(config.webSocketUrl)
      
      websocket.onopen = () => {
        setIsRecording(true)
        message.success('开始录音')
        startAudioCapture(websocket)
      }

      websocket.onmessage = (event) => {
        try {
          const result = JSON.parse(event.data)
          if (result.data && result.data.result) {
            const text = parseSpeechResult(result)
            if (text && onResult) {
              onResult(text)
            }
          }
        } catch (error) {
          console.error('解析语音结果失败', error)
        }
      }

      websocket.onerror = (error) => {
        console.error('WebSocket错误', error)
        message.error('语音识别连接失败')
        setIsRecording(false)
      }

      websocket.onclose = () => {
        setIsRecording(false)
      }

      setWs(websocket)
    } catch (error) {
      console.error('启动语音识别失败', error)
      message.error('语音识别启动失败')
    }
  }

  const startAudioCapture = (websocket) => {
    navigator.mediaDevices.getUserMedia({ audio: true })
      .then((stream) => {
        // 创建AudioContext进行音频处理
        const audioContext = new (window.AudioContext || window.webkitAudioContext)()
        audioContextRef.current = audioContext

        const source = audioContext.createMediaStreamSource(stream)
        const processor = audioContext.createScriptProcessor(4096, 1, 1)

        processor.onaudioprocess = (e) => {
          if (isRecording && websocket.readyState === WebSocket.OPEN) {
            const inputData = e.inputBuffer.getChannelData(0)
            // 将音频数据转换为PCM格式并发送
            // 实际实现需要根据科大讯飞的协议格式
            const pcmData = convertToPCM(inputData)
            websocket.send(pcmData)
          }
        }

        source.connect(processor)
        processor.connect(audioContext.destination)
      })
      .catch((error) => {
        console.error('获取音频流失败', error)
        message.error('无法访问麦克风')
      })
  }

  const convertToPCM = (float32Array) => {
    // 将Float32Array转换为PCM格式
    const buffer = new ArrayBuffer(float32Array.length * 2)
    const view = new DataView(buffer)
    let offset = 0
    for (let i = 0; i < float32Array.length; i++, offset += 2) {
      let s = Math.max(-1, Math.min(1, float32Array[i]))
      view.setInt16(offset, s < 0 ? s * 0x8000 : s * 0x7FFF, true)
    }
    return buffer
  }

  const parseSpeechResult = (result) => {
    // 解析科大讯飞的语音识别结果
    if (result.data && result.data.result) {
      const ws = result.data.result.ws
      if (ws && Array.isArray(ws)) {
        return ws.map(w => 
          w.cw.map(c => c.w).join('')
        ).join('')
      }
    }
    return ''
  }

  const stopRecording = () => {
    if (ws) {
      ws.close()
      setWs(null)
    }
    if (mediaRecorderRef.current) {
      mediaRecorderRef.current.stop()
    }
    if (audioContextRef.current) {
      audioContextRef.current.close()
    }
    setIsRecording(false)
    message.info('录音已停止')
  }

  // 简化版本：使用浏览器原生语音识别API（如果可用）
  const startBrowserSpeechRecognition = () => {
    if (!('webkitSpeechRecognition' in window) && !('SpeechRecognition' in window)) {
      message.warning('您的浏览器不支持语音识别，请使用Chrome浏览器')
      return
    }

    const SpeechRecognition = window.SpeechRecognition || window.webkitSpeechRecognition
    const recognition = new SpeechRecognition()
    recognition.lang = 'zh-CN'
    recognition.continuous = true
    recognition.interimResults = true

    recognition.onstart = () => {
      setIsRecording(true)
      message.success('开始语音识别')
    }

    recognition.onresult = (event) => {
      let finalTranscript = ''
      for (let i = event.resultIndex; i < event.results.length; i++) {
        const transcript = event.results[i][0].transcript
        if (event.results[i].isFinal) {
          finalTranscript += transcript
        }
      }
      if (finalTranscript && onResult) {
        onResult(finalTranscript)
      }
    }

    recognition.onerror = (event) => {
      console.error('语音识别错误', event.error)
      message.error('语音识别出错')
      setIsRecording(false)
    }

    recognition.onend = () => {
      setIsRecording(false)
    }

    recognition.start()
    setWs(recognition) // 临时存储recognition对象以便停止
  }

  const handleToggle = () => {
    if (isRecording) {
      stopRecording()
    } else {
      // 优先使用浏览器原生API（更简单）
      if ('webkitSpeechRecognition' in window || 'SpeechRecognition' in window) {
        startBrowserSpeechRecognition()
      } else {
        // 否则使用科大讯飞WebSocket
        startRecording()
      }
    }
  }

  return (
    <Button
      type={isRecording ? 'danger' : 'primary'}
      icon={isRecording ? <StopOutlined /> : <AudioOutlined />}
      onClick={handleToggle}
    >
      {isRecording ? '停止录音' : '语音输入'}
    </Button>
  )
}

export default SpeechInput

