import { useState, useRef, useEffect } from "react";
import {
    Bell,
    User,
    Settings,
    LogOut,
    CreditCard,
    Menu,
    X
} from "lucide-react";

import { Link, useLocation } from "react-router-dom";
import { ScanLine } from "lucide-react";

export default function Layout({ children }) {

    const [openProfile, setOpenProfile] = useState(false);
    const [openSidebar, setOpenSidebar] = useState(false);

    const profileRef = useRef();
    const sidebarRef = useRef();

    const location = useLocation();


    // Detect active page
    const activeMenu =
        location.pathname === "/accounts"
            ? "accounts"
            : "dashboard";


    // Header title
    const pageTitle =
        activeMenu === "accounts"
            ? "Accounts"
            : "Dashboard";



    // Close dropdown outside click
    useEffect(() => {

        function handleClickOutside(event) {

            if (
                profileRef.current &&
                !profileRef.current.contains(event.target)
            ) {
                setOpenProfile(false);
            }

            if (
                sidebarRef.current &&
                !sidebarRef.current.contains(event.target)
            ) {
                setOpenSidebar(false);
            }

        }

        document.addEventListener("mousedown", handleClickOutside);

        return () =>
            document.removeEventListener("mousedown", handleClickOutside);

    }, []);



    return (
        <div className="flex h-screen bg-white text-black">

            {/* Mobile overlay */}
            {openSidebar && (
                <div className="fixed inset-0 bg-black/30 z-40 lg:hidden"></div>
            )}



            {/* Sidebar */}
            <aside
                ref={sidebarRef}
                className={`
                    fixed lg:static z-50 top-0 left-0 h-full w-64 bg-white shadow-md
                    transform transition-transform duration-300
                    ${openSidebar ? "translate-x-0" : "-translate-x-full"}
                    lg:translate-x-0
                `}
            >

                {/* Logo */}
                <div className="p-4 border-b flex justify-between items-center">

                    {/* Logo + Name */}
                    <div className="flex items-center gap-1">

                        <img
                            src="/logo/rovo-logo.png"
                            alt="Logo"
                            className="h-14 w-auto object-contain"
                        />

                        <span className="text-3xl font-bold text-[#25366a]">
                            Rovo Boo
                        </span>

                    </div>

                    {/* Close Button */}
                    <button
                        className="lg:hidden"
                        onClick={() => setOpenSidebar(false)}
                    >
                        <X size={20} />
                    </button>

                </div>


                {/* Menu */}
                <nav className="p-4 space-y-2">

                    <Link to="/">
                        <div
                            className="p-2 rounded cursor-pointer transition"
                            style={{
                                backgroundColor:
                                    activeMenu === "dashboard"
                                        ? "#25366a"
                                        : "transparent",
                                color:
                                    activeMenu === "dashboard"
                                        ? "white"
                                        : "black"
                            }}
                        >
                            Dashboard
                        </div>
                    </Link>


                    <Link to="/accounts">
                        <div
                            className="p-2 rounded cursor-pointer transition"
                            style={{
                                backgroundColor:
                                    activeMenu === "accounts"
                                        ? "#25366a"
                                        : "transparent",
                                color:
                                    activeMenu === "accounts"
                                        ? "white"
                                        : "black"
                            }}
                        >
                            Accounts
                        </div>
                    </Link>

                </nav>

            </aside>



            {/* Main */}
            <div className="flex-1 flex flex-col w-full">


                {/* Header */}
                <header className="bg-white shadow px-4 lg:px-6 py-3 flex justify-between items-center">


                    {/* Left */}
                    <div className="flex items-center gap-3">

                        <button
                            className="lg:hidden"
                            onClick={() => setOpenSidebar(true)}
                        >
                            <Menu size={24} />
                        </button>

                        <h1
                            className="font-semibold text-lg"
                            style={{ color: "#25366a" }}
                        >
                            {pageTitle}
                        </h1>

                    </div>

                    {/* Right */}
                    <div className="flex items-center gap-4">

                        {/* Scan Button */}
                        <Link to="/scan">
                            <button
                                className="flex items-center gap-2 px-3 py-2 rounded-lg text-white hover:opacity-90 transition"
                                style={{ backgroundColor: "#25366a" }}
                            >
                                <ScanLine size={18} />
                                <span className="hidden sm:inline">Scan</span>
                            </button>
                        </Link>


                        {/* Notification */}
                        <Bell
                            className="cursor-pointer"
                            color="#25366a"
                        />


                        {/* Profile */}
                        <div className="relative" ref={profileRef}>

                            <img
                                src="https://i.pravatar.cc/40"
                                alt="profile"
                                className="w-10 h-10 rounded-full cursor-pointer border"
                                style={{ borderColor: "#25366a" }}
                                onClick={() => setOpenProfile(!openProfile)}
                            />


                            {openProfile && (

                                <div className="absolute right-0 mt-3 w-56 bg-white rounded-xl shadow-lg border">

                                    <div className="p-4 border-b">

                                        <p className="font-semibold">
                                            Master User
                                        </p>

                                        <p className="text-sm text-gray-500">
                                            master@email.com
                                        </p>

                                    </div>


                                    <div className="p-2">

                                        <div className="flex items-center gap-2 p-2 hover:bg-gray-100 rounded cursor-pointer">
                                            <User size={16} />
                                            Profile
                                        </div>

                                        <div className="flex items-center gap-2 p-2 hover:bg-gray-100 rounded cursor-pointer">
                                            <Settings size={16} />
                                            Settings
                                        </div>

                                        <div className="flex items-center gap-2 p-2 hover:bg-gray-100 rounded cursor-pointer">
                                            <CreditCard size={16} />
                                            Billing
                                        </div>

                                        <hr className="my-2" />

                                        <div className="flex items-center gap-2 p-2 hover:bg-red-100 text-red-600 rounded cursor-pointer">
                                            <LogOut size={16} />
                                            Logout
                                        </div>

                                    </div>

                                </div>

                            )}

                        </div>

                    </div>


                </header>



                {/* Content */}
                <main className="p-4 lg:p-6 flex-1 overflow-auto bg-white">

                    {children}

                </main>


            </div>

        </div>
    );

}
