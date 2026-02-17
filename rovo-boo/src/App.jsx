import Layout from "./components/Layout";
import Dashboard from "./pages/Dashboard";
import Accounts from "./pages/Accounts";
import Scan from "./pages/Scan";

import { Routes, Route } from "react-router-dom";

function App() {

  return (
    <Layout>

      <Routes>

        <Route path="/" element={<Dashboard />} />

        <Route path="/accounts" element={<Accounts />} />

        <Route path="/scan" element={<Scan />} />

      </Routes>


    </Layout>
  );

}

export default App;
