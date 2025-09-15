import { useEffect, useState } from 'react'
import { useNavigate, useParams } from 'react-router-dom'
import { getProductById, updateProduct, createProduct } from '../../services/productService'

const empty = { name: '', category: '', price: '', quantity: '' }

export default function ProductForm() {
  const { id } = useParams()
  const editing = Boolean(id)
  const [form, setForm] = useState(empty)
  const [submitting, setSubmitting] = useState(false)
  const [error, setError] = useState('')
  const navigate = useNavigate()

  useEffect(() => {
    const load = async () => {
      if (!editing) return
      const p = await getProductById(id)
      if (!p) { navigate('/products'); return }
      setForm({ name: p.name, category: p.category, price: String(p.price), quantity: String(p.quantity) })
    }
    load()
  }, [id])

  const onChange = (e) => {
    const { name, value } = e.target
    setForm(prev => ({ ...prev, [name]: value }))
  }

  const onSubmit = async (e) => {
    e.preventDefault()
    setError('')
    setSubmitting(true)
    try {
      const payload = { name: form.name.trim(), category: form.category.trim(), price: Number(form.price), quantity: Number(form.quantity) }
      if (editing) { await updateProduct(id, payload) } else { await createProduct(payload) }
      navigate('/products')
    } catch (e2) {
      setError(e2.message || 'Save failed')
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <div className='py-3'>
      <h3 className='mb-3'>{editing ? 'Edit Product' : 'Add Product'}</h3>
      {error && <div className='alert alert-danger'>{error}</div>}
      <form onSubmit={onSubmit} className='row g-3'>
        <div className='col-md-6'>
          <label className='form-label'>Name</label>
          <input className='form-control' name='name' value={form.name} onChange={onChange} required />
        </div>
        <div className='col-md-6'>
          <label className='form-label'>Category</label>
          <input className='form-control' name='category' value={form.category} onChange={onChange} required />
        </div>
        <div className='col-md-6'>
          <label className='form-label'>Price (₹)</label>
          <input type='number' min='0' className='form-control' name='price' value={form.price} onChange={onChange} required />
        </div>
        <div className='col-md-6'>
          <label className='form-label'>Quantity</label>
          <input type='number' min='0' className='form-control' name='quantity' value={form.quantity} onChange={onChange} required />
        </div>
        <div className='col-12'>
          <button disabled={submitting} className='btn btn-primary me-2' type='submit'>{submitting ? 'Saving...' : 'Save'}</button>
          <button type='button' className='btn btn-secondary' onClick={() => navigate('/products')}>Cancel</button>
        </div>
      </form>
    </div>
  )
}
