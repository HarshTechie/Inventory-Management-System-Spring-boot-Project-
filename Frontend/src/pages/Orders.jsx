import { Routes, Route, Navigate } from 'react-router-dom'
import OrderList from '../components/orders/OrderList'
import PlaceOrder from '../components/orders/PlaceOrder'

export default function Orders() {
  return (
    <Routes>
      <Route index element={<OrderList />} />
      <Route path='new' element={<PlaceOrder />} />
      <Route path='*' element={<Navigate to='.' />} />
    </Routes>
  )
}
