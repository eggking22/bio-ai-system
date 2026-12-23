import {defineConfig,searchForWorkspaceRoot} from "vite";
import tailwindcss from "@tailwindcss/vite";
export default defineConfig({
 base:"/teacher/",
 esbuild:{jsx:"automatic"},
 plugins:[tailwindcss()],
 server:{host:"127.0.0.1",port:8000,strictPort:true,
 fs:{allow:[searchForWorkspaceRoot(".")]},
 proxy:{"/api":{target:"http://127.0.0.1:8001",changeOrigin:true},"/health":{target:"http://127.0.0.1:8001",changeOrigin:true}}}
});
