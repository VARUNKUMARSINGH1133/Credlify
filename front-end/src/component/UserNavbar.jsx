import React, { useContext,useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { AuthContext } from '../context/AuthContext';
import ChangePassword from '../pages/ChangePassword/ChangePassword';
const UserNavbar = () => {
  const { user, token, logout } = useContext(AuthContext);
  const navigate = useNavigate();

  const orgName = "Credlify";

  const handleProfileClick = () => {
    if (user && user.userId) {
      navigate(`/profile/me/${user.userId}`);
    } else {
      navigate('/profile'); 
    }
  };
const [showModal, setShowModal] = useState(false);

  const handleLogoutClick = () => {
    if (logout) {
      logout(); 
      navigate('/login');
    }
  };

  return (
    <nav className="bg-white shadow flex items-center justify-between px-6 py-4">
      <div className="text-2xl font-bold text-blue-700">{orgName}</div>
      <div className="flex space-x-6">
        <Link to="/" className="text-gray-700 hover:text-blue-600 font-medium">Home</Link>
        {!user || !token ? (
          <>
            <Link to="/login" className="text-gray-700 hover:text-blue-600 font-medium">Login</Link>
            <Link to="/register" className="text-gray-700 hover:text-green-600 font-medium">Sign Up</Link>
          </>
        ) : (
          <>
            <button
              onClick={handleProfileClick}
              className="text-gray-700 hover:text-blue-600 font-medium"
            >
              My Profile
            </button>
            <button
              onClick={() => setShowModal(true)}
              className="text-gray-700 hover:text-purple-600 font-medium"
            >
              Change Password
            </button>
            
      
            <button
              onClick={handleLogoutClick}
              className="text-gray-700 hover:text-red-600 font-medium"
            >
              Logout
            </button>
          </>
        )}
        
      </div>
      
      <div className="flex items-center">
        {user && user.role && (
          <span className="ml-4 px-3 py-1 rounded-full bg-blue-100 text-blue-700 text-sm font-semibold uppercase">
            {user.role?user.role:"Customer"}
          </span>
        )}
      </div>
      {showModal && (
        <ChangePassword
          userId={user.userId}
          onClose={() => setShowModal(false)}
        />
      )}
    </nav>
  );
};

export default UserNavbar;

