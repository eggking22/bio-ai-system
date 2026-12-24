import type {LoginProfile} from "../api/auth";

/** 开发时切换两端端口，部署时保持同源；保留 hostname，避免丢失登录 Cookie。 */
export function roleUrl(role:LoginProfile["role"],page="graph"):string{
 const url=new URL(location.href);
 if(url.port==="8000" || url.port==="8002")url.port=role==="teacher"?"8000":"8002";
 url.pathname=`/${role}/${page}`;
 url.search="";
 url.hash="";
 return url.href;
}
