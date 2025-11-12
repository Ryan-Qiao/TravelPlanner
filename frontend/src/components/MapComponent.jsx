import React, { useEffect, useRef, useState } from 'react'
import AMapLoader from '@amap/amap-jsapi-loader'

const MapComponent = ({ destination, itinerary = [], height = '400px' }) => {
  const mapRef = useRef(null)
  const mapInstance = useRef(null)
  const [mapLoaded, setMapLoaded] = useState(false)
  const [error, setError] = useState(null)

  useEffect(() => {
    loadMap()
    return () => {
      if (mapInstance.current) {
        mapInstance.current.destroy()
      }
    }
  }, [destination])

  useEffect(() => {
    if (mapLoaded && mapInstance.current && destination) {
      addMarkers()
    }
  }, [mapLoaded, itinerary])

  const loadMap = async () => {
    try {
      const configRes = await fetch('/api/map/config')
      if (!configRes.ok) {
        throw new Error('获取地图配置失败')
      }
      const config = await configRes.json()

      if (!config.apiKey) {
        setError('未配置高德地图 API KEY，请在后台配置后刷新页面。')
        return
      }

      const AMap = await AMapLoader.load({
        key: config.apiKey,
        version: '2.0',
        plugins: ['AMap.Geocoder', 'AMap.PlaceSearch', 'AMap.Driving']
      })

      mapInstance.current = new AMap.Map(mapRef.current, {
        zoom: 11,
        center: [116.397428, 39.90923]
      })

      setMapLoaded(true)

      if (destination) {
        geocodeDestination(destination, AMap)
      }
    } catch (err) {
      console.error('地图加载失败', err)
      setError('地图加载失败，请检查网络或高德地图配置。')
    }
  }

  const geocodeDestination = async (address, AMap) => {
    try {
      const response = await fetch(`/api/map/geocode?address=${encodeURIComponent(address)}`)
      const data = await response.json()
      
      if (data.longitude && data.latitude) {
        mapInstance.current.setCenter([data.longitude, data.latitude])
        mapInstance.current.setZoom(13)
        
        // 添加目的地标记
        new AMap.Marker({
          position: [data.longitude, data.latitude],
          title: destination,
          map: mapInstance.current
        })
      } else {
        setError('地理编码失败，请确认目的地名称是否正确。')
      }
    } catch (error) {
      console.error('地理编码失败', error)
      setError('地理编码失败，请稍后重试。')
    }
  }

  const addMarkers = () => {
    if (!mapInstance.current || !itinerary.length) return

    // 清除现有标记
    mapInstance.current.clearMap()

    // 为行程中的地点添加标记
    itinerary.forEach((day) => {
      if (day.activities) {
        day.activities.forEach(async (activity) => {
          if (activity.location) {
            try {
              const response = await fetch(
                `/api/map/geocode?address=${encodeURIComponent(activity.location)}`
              )
              const data = await response.json()
              
              if (data.longitude && data.latitude && window.AMap) {
                new window.AMap.Marker({
                  position: [data.longitude, data.latitude],
                  title: activity.location,
                  map: mapInstance.current
                })
              }
            } catch (error) {
              console.error('添加标记失败', error)
              setError('部分地点标记失败，已尽量显示可识别的位置。')
            }
          }
        })
      }
    })
  }

  if (error) {
    return (
      <div
        style={{
          width: '100%',
          height: height,
          border: '1px solid #d9d9d9',
          borderRadius: '4px',
          display: 'flex',
          alignItems: 'center',
          justifyContent: 'center',
          color: '#999',
          textAlign: 'center',
          padding: '16px'
        }}
      >
        {error}
      </div>
    )
  }

  return (
    <div 
      ref={mapRef} 
      style={{ 
        width: '100%', 
        height: height,
        border: '1px solid #d9d9d9',
        borderRadius: '4px'
      }} 
    />
  )
}

export default MapComponent

