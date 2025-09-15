export default function ProductCard({ product, onEdit, onDelete }) {
  return (
    <div className='card mb-3'>
      <div className='card-body d-flex justify-content-between align-items-center'>
        <div>
          <h5 className='card-title mb-1'>{product.name}</h5>
          <div className='text-muted small'>
            {product.category} -  ₹{product.price} -  Qty: {product.quantity}
          </div>
        </div>
        <div className='d-flex gap-2'>
          <button className='btn btn-sm btn-outline-primary' onClick={onEdit}>Edit</button>
          <button className='btn btn-sm btn-outline-danger' onClick={onDelete}>Delete</button>
        </div>
      </div>
    </div>
  )
}
