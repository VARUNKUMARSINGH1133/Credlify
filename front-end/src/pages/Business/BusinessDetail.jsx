import React, { useEffect, useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import UserNavbar from '../../component/UserNavbar';

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL;

const BusinessDetail = () => {
  const { businessId } = useParams();
  const [business, setBusiness] = useState(null);
  const [error, setError] = useState('');
  const navigate = useNavigate();

  useEffect(() => {
    const token = localStorage.getItem('token');
    fetch(`${API_BASE_URL}/getBusinessById/${businessId}`, {
      headers: {
        'Authorization': `Bearer ${token}`
      }
    })
      .then(res => {
        if (!res.ok) throw new Error('Failed to fetch business');
        return res.json();
      })
      .then(setBusiness)
      .catch(err => setError(err.message));
  }, [businessId]);

  const handleUpdate = () => {
    navigate(`/business/update/${businessId}`);
  };

  if (error) return <div>{error}</div>;
  if (!business) return <div>Loading...</div>;

  return (
    <div className="min-h-screen bg-gray-100">
      <UserNavbar />
      <div className="max-w-xl mx-auto mt-10 bg-white shadow-lg rounded-lg p-8">
        <h2 className="text-2xl font-bold mb-6 text-gray-800">{business.businessName}</h2>
        <div className="space-y-2 mb-6">
          <p><strong>Address:</strong> {business.address}</p>
          <p><strong>Email:</strong> {business.contactEmail}</p>
          <p><strong>Phone:</strong> {business.contactPhone}</p>
        </div>
        <button
          onClick={handleUpdate}
          className="bg-yellow-600 hover:bg-yellow-700 text-white font-semibold py-2 px-4 rounded shadow"
        >
          Update Business
        </button>
      </div>
    </div>
  );
};

export default BusinessDetail;