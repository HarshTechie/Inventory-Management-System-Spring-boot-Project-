import { Routes, Route, Navigate } from 'react-router-dom'
import ProductList from '../components/products/ProductList'
import ProductForm from '../components/products/ProductForm'

export default function Products() {
  return (
    <Routes>
      <Route index element={<ProductList />} />
      <Route path='add' element={<ProductForm />} />
      <Route path='edit/:id' element={<ProductForm />} />
      <Route path='*' element={<Navigate to='.' />} />
    </Routes>
  )
}
