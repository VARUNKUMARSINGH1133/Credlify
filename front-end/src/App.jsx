import './App.css'
import React from 'react';
import {Routes,Route, BrowserRouter} from 'react-router-dom'

import PageNotFound from './pages/PageNotFound';
import Login from './component/Login';
import Logout from './component/Logout';
import Home from './pages/admin/HomePage.jsx';
import SignUp from './component/SignUp';
import ProfilePage from './pages/admin/ProfilePage.jsx';
import UserList from './pages/admin/UserList.jsx';
import UserDetail from './pages/admin/UserDetail.jsx';
import UserLogin from './component/UserLogin';
import UserHome from './pages/User/UserHome';
import UserProfilePage from './pages/User/UserProfilePage';
import AddBusiness from './pages/Business/AddBusiness.jsx';
import BusinessList from './pages/Business/BusinessList.jsx';
import BusinessDetail from './pages/Business/BusinessDetail.jsx';
import UpdateBusiness from './pages/Business/UpdatedBusiness.jsx';
import StaffDetail from './pages/Staff/StaffDetail.jsx';
import StaffList from './pages/Staff/StaffList.jsx';
import UpdateStaff from './pages/Staff/UpdateStaff';
import AddStaff from './pages/Staff/AddStaff';
import CustomerList from './pages/Customer/CustomerList.jsx';
import CustomerDetail from './pages/Customer/CustomerDetail';
import UpdateCustomer from './pages/Customer/UpdateCustomer.jsx';
import AddCustomer from './pages/Customer/AddCustomer';
import AllLedgers from './pages/Ledger/AllLedgers.jsx';
import LedgerDetail from './pages/Ledger/LedgerDetail.jsx';
import SelectLedger from './pages/Ledger/SelectLedger.jsx';
import RecordPayment from './pages/Ledger/RecordPayment.jsx';
// import Analytics from './pages/Admin/Analytics.jsx'
function App() {  
  return (
  <Routes>
    <Route path="/record-payment/:ledgerId"element={<RecordPayment/>}/>
    <Route path="/ledgers/select"element={<SelectLedger/>}/>
    <Route path="/ledgers/:ledgerId" element={<LedgerDetail />} />
    <Route path="/ledgers"element={<AllLedgers/>}/>
    <Route path="/customers/update/:customerId"element={<CustomerDetail/>}></Route>
    <Route path="/customers/detail/:customerId"element={<UpdateCustomer/>}></Route>
    <Route path="/customers/add/:ownerId"element={<AddCustomer/>}></Route>
    <Route path="/profile/me/:ownerId/customers"element={<CustomerList/>}/>
    <Route path="/staff/:ownerId"element={<StaffList/>}/>
    <Route path="/staff/add/:ownerId"element={<AddStaff/>}/>
    <Route path="/staff/detail/:staffId"element={<StaffDetail/>}/>
    <Route path="/staff/update/:staffId"element={<UpdateStaff/>}/>
    <Route path="/business/:businessId"element={<UpdateBusiness/>}/>
    <Route path="/businesses/:ownerId"element={<BusinessList/>}/>
    <Route path="/business/:businessId"element={<BusinessDetail/>}/>
    <Route path= "/add-business"element={<AddBusiness/>}/>
    <Route path="/profile/me/:id" element={<UserProfilePage />} />
    <Route path="/" element={<UserHome/>}></Route>
    <Route path="/login" element={<UserLogin/>}></Route>
    <Route path="/admin" element ={<Home/>}></Route>
    <Route path="/admin/login" element={<Login/>}></Route>
    <Route path="/admin/logout" element={<Logout/>}></Route>
    <Route path="/admin/profile" element={<ProfilePage />} />
    <Route path="/admin/profile/me/:id" element={<ProfilePage />} />
    <Route path="/admin/users" element={<UserList/>}/>
    <Route path="/admin/users/:id" element={<UserDetail />} />
    <Route path="/register" element={<SignUp/>}></Route>

    <Route path="*" element={<PageNotFound />} /> {/* Catch-all route */}
  </Routes>
  )
}
export default App