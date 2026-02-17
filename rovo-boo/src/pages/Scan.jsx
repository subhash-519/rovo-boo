// import { useEffect, useRef, useState } from "react";
// import { Camera, ArrowLeft } from "lucide-react";
// import { useNavigate } from "react-router-dom";
// import BASE_URL from "../api/api.js";

// export default function Scan() {

//     const videoRef = useRef(null);
//     const canvasRef = useRef(null);
//     const streamRef = useRef(null);

//     const navigate = useNavigate();

//     const [loading, setLoading] = useState(false);
//     const [cameraReady, setCameraReady] = useState(false);
//     const [cameraStarted, setCameraStarted] = useState(false);


//     // START CAMERA ONLY ON BUTTON CLICK
//     async function startCamera() {

//         try {

//             // Check browser support
//             if (!navigator.mediaDevices || !navigator.mediaDevices.getUserMedia) {
//                 alert("Camera not supported on this device");
//                 return;
//             }

//             const stream = await navigator.mediaDevices.getUserMedia({
//                 video: {
//                     facingMode: { ideal: "environment" }
//                 },
//                 audio: false
//             });

//             streamRef.current = stream;

//             if (videoRef.current) {

//                 videoRef.current.srcObject = stream;

//                 videoRef.current.onloadedmetadata = async () => {
//                     await videoRef.current.play();
//                     setCameraReady(true);
//                     setCameraStarted(true);
//                 };

//             }

//         } catch (err) {

//             console.error("Camera error:", err);

//             if (err.name === "NotAllowedError")
//                 alert("Camera permission denied. Please allow camera access.");

//             else if (err.name === "NotFoundError")
//                 alert("No camera found on device.");

//             else
//                 alert("Camera error: " + err.message);

//         }

//     }


//     function stopCamera() {

//         if (streamRef.current) {

//             streamRef.current.getTracks().forEach(track => track.stop());

//             streamRef.current = null;

//         }

//         setCameraReady(false);
//         setCameraStarted(false);

//     }


//     useEffect(() => {

//         return () => stopCamera();

//     }, []);



//     // CAPTURE IMAGE
//     async function captureAndSend() {

//         if (!cameraReady) {
//             alert("Camera not ready");
//             return;
//         }

//         const video = videoRef.current;
//         const canvas = canvasRef.current;

//         setLoading(true);

//         // use native resolution
//         const width = video.videoWidth;
//         const height = video.videoHeight;

//         canvas.width = width;
//         canvas.height = height;

//         const ctx = canvas.getContext("2d");

//         // improve sharpness
//         ctx.imageSmoothingEnabled = true;
//         ctx.imageSmoothingQuality = "high";

//         ctx.drawImage(video, 0, 0, width, height);

//         canvas.toBlob(async (blob) => {

//             if (!blob) {
//                 alert("Capture failed");
//                 setLoading(false);
//                 return;
//             }

//             const formData = new FormData();
//             formData.append("file", blob, "scan.jpg");

//             try {

//                 const response = await fetch(`${BASE_URL}/scan`, {
//                     method: "POST",
//                     headers: {
//                         "ngrok-skip-browser-warning": "true"
//                     },
//                     body: formData
//                 });

//                 if (!response.ok)
//                     throw new Error(await response.text());

//                 alert("Upload successful");

//                 stopCamera();

//                 navigate("/accounts");

//             } catch (error) {

//                 alert("Upload failed: " + error.message);

//             }

//             setLoading(false);

//         }, "image/jpeg", 0.95); // increased quality
//     }




//     return (
//         <div className="relative h-screen bg-black">


//             {/* BACK */}
//             <button
//                 onClick={() => {
//                     stopCamera();
//                     navigate(-1);
//                 }}
//                 className="absolute top-5 left-5 z-10 bg-white p-2 rounded-full"
//             >
//                 <ArrowLeft />
//             </button>


//             {/* VIDEO */}
//             <video
//                 ref={videoRef}
//                 playsInline
//                 muted
//                 className="w-full h-full object-cover"
//             />


//             <canvas ref={canvasRef} className="hidden" />


//             {/* START CAMERA BUTTON */}
//             {!cameraStarted && (
//                 <button
//                     onClick={startCamera}
//                     className="absolute bottom-24 left-1/2 -translate-x-1/2 bg-green-600 text-white px-6 py-3 rounded-xl"
//                 >
//                     Start Camera
//                 </button>
//             )}


//             {/* CAPTURE BUTTON */}
//             {cameraStarted && (
//                 <button
//                     onClick={captureAndSend}
//                     disabled={loading}
//                     className="absolute bottom-10 left-1/2 -translate-x-1/2 bg-[#25366a] text-white px-6 py-3 rounded-xl flex items-center gap-2"
//                 >
//                     <Camera size={20} />
//                     {loading ? "Uploading..." : "Capture"}
//                 </button>
//             )}

//         </div>
//     );

// }

import { useRef, useState } from "react";
import { Camera, ArrowLeft } from "lucide-react";
import { useNavigate } from "react-router-dom";
import BASE_URL from "../api/api.js";

export default function Scan() {

    const fileInputRef = useRef();

    const navigate = useNavigate();

    const [loading, setLoading] = useState(false);


    function openCamera() {

        fileInputRef.current.click();

    }


    async function handleFileChange(e) {

        const file = e.target.files[0];

        if (!file) return;

        setLoading(true);

        const formData = new FormData();
        formData.append("file", file);

        try {

            const response = await fetch(`${BASE_URL}/scan`, {
                method: "POST",
                headers: {
                    "ngrok-skip-browser-warning": "true"
                },
                body: formData
            });

            if (!response.ok)
                throw new Error(await response.text());

            alert("Upload successful");

            navigate("/accounts");

        } catch (error) {

            alert("Upload failed: " + error.message);

        }

        setLoading(false);

    }


    return (

        <div className="h-screen flex flex-col justify-center items-center bg-black text-white">

            <ArrowLeft
                className="absolute top-5 left-5 cursor-pointer"
                onClick={() => navigate(-1)}
            />

            <Camera size={80} className="mb-6" />

            <button
                onClick={openCamera}
                disabled={loading}
                className="bg-[#25366a] px-6 py-3 rounded-xl"
            >
                {loading ? "Uploading..." : "Open Camera"}
            </button>


            <input
                ref={fileInputRef}
                type="file"
                accept="image/*"
                capture="environment"
                onChange={handleFileChange}
                hidden
            />

        </div>

    );

}

