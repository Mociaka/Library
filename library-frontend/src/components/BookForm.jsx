import { useState, useEffect } from 'react';
import api from '../services/api';
import axios from 'axios';
import { Save, X, Image as ImageIcon, FileText } from 'lucide-react';

const BookForm = ({ book, onClose }) => {
  const isEditing = !!book;
  
  const [formData, setFormData] = useState({
    title: '',
    author: '',
    prise: '',
    pages: '',
    language: '',
    description: '',
    imageUrl: '',
    dataObjectName: '' // replaced 'data' field
  });

  const [imageFile, setImageFile] = useState(null);
  const [pdfFile, setPdfFile] = useState(null);
  const [previewUrl, setPreviewUrl] = useState('');
  const [saving, setSaving] = useState(false);

  useEffect(() => {
    if (book) {
      setFormData({
        title: book.title || '',
        author: book.author || '',
        prise: book.prise || book.price || '',
        pages: book.pages || '',
        language: book.language || '',
        description: book.description || '',
        imageUrl: book.imageUrl || '',
        dataObjectName: book.dataObjectName || ''
      });
      setPreviewUrl(book.imageUrl || '');
    }
  }, [book]);

  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData((prev) => ({ ...prev, [name]: value }));
    
    if (name === 'imageUrl' && !imageFile) {
      setPreviewUrl(value);
    }
  };

  const handleImageChange = (e) => {
    const file = e.target.files[0];
    if (file) {
      setImageFile(file);
      setPreviewUrl(URL.createObjectURL(file));
    }
  };

  const handlePdfChange = (e) => {
    const file = e.target.files[0];
    if (file) {
      setPdfFile(file);
    }
  };

  const uploadToMinio = async (file, endpoint) => {
    const res = await api.get(`${endpoint}?fileName=${encodeURIComponent(file.name)}`);
    const { uploadUrl, objectName } = res.data;
    
    await axios.put(uploadUrl, file, {
      headers: {
        'Content-Type': file.type
      }
    });

    return objectName;
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setSaving(true);
    
    try {
      let finalImageUrl = formData.imageUrl;
      if (imageFile) {
        finalImageUrl = await uploadToMinio(imageFile, '/api/images/upload-url');
      }

      let finalDataObjectName = formData.dataObjectName;
      if (pdfFile) {
        finalDataObjectName = await uploadToMinio(pdfFile, '/api/files/upload-url');
      }
      
      const payload = {
        ...formData,
        imageUrl: finalImageUrl || null,
        dataObjectName: finalDataObjectName || null,
        prise: parseInt(formData.prise) || 0,
        pages: parseInt(formData.pages) || 0,
      };

      if (isEditing) {
        await api.put(`/api/books/${book.id}`, payload);
      } else {
        await api.post('/api/books', payload);
      }
      onClose(true); // Close and refresh
    } catch (err) {
      console.error("Failed to save book", err);
      alert("Error saving book. Check console for details.");
    } finally {
      setSaving(false);
    }
  };

  return (
    <div style={{ background: 'var(--card-bg)', border: '1px solid var(--card-border)', borderRadius: '12px', padding: '2rem' }}>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '2rem' }}>
        <h2 style={{ margin: 0 }}>{isEditing ? 'Edit Book' : 'Add New Book'}</h2>
        <button className="admin-action-btn" onClick={() => onClose(false)}>
          <X size={24} />
        </button>
      </div>

      <form onSubmit={handleSubmit}>
        <div className="form-row">
          <div>
            <div className="form-group">
              <label className="form-label">Title</label>
              <input type="text" name="title" className="form-control" value={formData.title} onChange={handleChange} required />
            </div>
            <div className="form-group">
              <label className="form-label">Author</label>
              <input type="text" name="author" className="form-control" value={formData.author} onChange={handleChange} required />
            </div>
            <div className="form-group">
              <label className="form-label">Price ($)</label>
              <input type="number" name="prise" className="form-control" value={formData.prise} onChange={handleChange} required />
            </div>
            <div className="form-row">
              <div className="form-group">
                <label className="form-label">Pages</label>
                <input type="number" name="pages" className="form-control" value={formData.pages} onChange={handleChange} />
              </div>
              <div className="form-group">
                <label className="form-label">Language</label>
                <input type="text" name="language" className="form-control" value={formData.language} onChange={handleChange} />
              </div>
            </div>
            <div className="form-group">
              <label className="form-label">Description</label>
              <textarea name="description" className="form-control" rows="4" value={formData.description} onChange={handleChange}></textarea>
            </div>
            
            <div className="form-group">
              <label className="form-label">Upload Book PDF (.pdf)</label>
              <div style={{ display: 'flex', alignItems: 'center', gap: '1rem' }}>
                <input type="file" accept="application/pdf" className="form-control" onChange={handlePdfChange} />
                {pdfFile ? <span style={{color: 'var(--success-color)'}}>Selected</span> : (formData.dataObjectName && <span style={{color: 'var(--text-secondary)'}}>Has PDF</span>)}
              </div>
            </div>
          </div>
          
          <div>
            <div className="form-group">
              <label className="form-label">Image URL (Or empty line below)</label>
              <input type="text" name="imageUrl" className="form-control" value={formData.imageUrl} onChange={handleChange} placeholder="https://example.com/image.jpg" />
            </div>
            <div className="form-group">
              <label className="form-label">Upload Cover File</label>
              <input type="file" accept="image/*" className="form-control" onChange={handleImageChange} />
            </div>
            
            <label className="form-label">Live Preview</label>
            <div style={{ width: '100%', height: '350px', border: '1px dashed var(--card-border)', borderRadius: '12px', display: 'flex', alignItems: 'center', justifyContent: 'center', background: 'rgba(0,0,0,0.2)', overflow: 'hidden' }}>
              {previewUrl ? (
                <img src={previewUrl} alt="Preview" style={{ width: '100%', height: '100%', objectFit: 'cover' }} />
              ) : (
                <div style={{ textAlign: 'center', color: 'var(--text-secondary)' }}>
                  <ImageIcon size={48} opacity={0.5} style={{ margin: '0 auto', marginBottom: '0.5rem' }} />
                  <p>No Image Provided</p>
                </div>
              )}
            </div>
          </div>
        </div>

        <div style={{ marginTop: '2rem', display: 'flex', gap: '1rem', justifyContent: 'flex-end' }}>
          <button type="button" className="btn btn-secondary" onClick={() => onClose(false)} disabled={saving}>
            Cancel
          </button>
          <button type="submit" className="btn" disabled={saving}>
            <Save size={18} />
            {saving ? 'Saving...' : 'Save Book'}
          </button>
        </div>
      </form>
    </div>
  );
};

export default BookForm;
