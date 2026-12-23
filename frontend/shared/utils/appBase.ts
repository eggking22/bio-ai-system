/** 当前应用的路由前缀，公共组件不依赖任何端的页面。 */
export const appBase=location.pathname.startsWith("/student/")?"/student/":"/teacher/";
