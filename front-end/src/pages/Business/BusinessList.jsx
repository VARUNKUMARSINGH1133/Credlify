import React, { useEffect, useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import UserNavbar from '../../component/UserNavbar';

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL;

const BusinessList = () => {
  const { ownerId } = useParams();
  const [businesses, setBusinesses] = useState([]);
  const [error, setError] = useState('');
  const navigate = useNavigate();

  useEffect(() => {
    const token = localStorage.getItem('token');
    fetch(`${API_BASE_URL}/allbusiness/${ownerId}`, {
      headers: {
        'Authorization': `Bearer ${token}`
      }
    })
      .then(res => {
        if (!res.ok) throw new Error('Failed to fetch businesses');
        return res.json();
      })
      .then(setBusinesses)
      .catch(err => setError(err.message));
  }, [ownerId]);

  const handleBusinessClick = (businessId) => {
    navigate(`/business/${businessId}`);
  };

  return (
    <div className="min-h-screen bg-gray-100">
      <UserNavbar />
      <div className="max-w-xl mx-auto mt-10 bg-white shadow-lg rounded-lg p-8">
        <h2 className="text-2xl font-bold mb-6 text-gray-800">My Businesses</h2>
        {error && <div className="text-red-600 mb-4">{error}</div>}
        <ul className="space-y-3">
          {businesses.length > 0 ? (
            businesses.map(business => (
              <li
                key={business.id}
                className="bg-gray-50 rounded px-3 py-2 shadow-sm cursor-pointer hover:bg-blue-50"
                onClick={() => handleBusinessClick(business.id)}
              >
                <span className="font-semibold">{business.businessName}</span>
                <span className="text-gray-500 ml-2">(ID: {business.id})</span>
              </li>
            ))
          ) : (
            <li className="text-gray-500">No businesses found.</li>
          )}
        </ul>
      </div>
    </div>
  );
};

export default BusinessList;