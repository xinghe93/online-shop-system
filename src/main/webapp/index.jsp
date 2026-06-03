<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!doctype html>
<html lang="zh-CN">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>在线购物系统后端</title>
  <style>
    body {
      margin: 0;
      font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", "Microsoft YaHei", Arial, sans-serif;
      color: #20242c;
      background: #f5f7fb;
    }

    main {
      max-width: 880px;
      margin: 0 auto;
      padding: 48px 24px;
    }

    h1 {
      margin: 0 0 8px;
      font-size: 28px;
      letter-spacing: 0;
    }

    p {
      margin: 0 0 24px;
      color: #687384;
      line-height: 1.7;
    }

    .panel {
      padding: 22px;
      border: 1px solid #dfe5ef;
      border-radius: 8px;
      background: #fff;
    }

    .api-list {
      display: grid;
      gap: 12px;
      margin: 0;
      padding: 0;
      list-style: none;
    }

    .api-list a {
      display: flex;
      justify-content: space-between;
      gap: 16px;
      padding: 12px 14px;
      border: 1px solid #dfe5ef;
      border-radius: 6px;
      color: #0f766e;
      text-decoration: none;
      background: #f8fafc;
    }

    code {
      color: #414854;
    }
  </style>
</head>
<body>
<main>
  <h1>在线购物系统后端服务</h1>
  <p>当前 Tomcat 应用已启动。前端页面请访问 Vue 开发服务器，后端接口返回 JSON 数据。</p>

  <section class="panel">
    <ul class="api-list">
      <li>
        <a href="${pageContext.request.contextPath}/api/products">
          <span>商品分页接口</span>
          <code>GET /api/products</code>
        </a>
      </li>
      <li>
        <a href="${pageContext.request.contextPath}/api/products/detail?id=1">
          <span>商品详情接口</span>
          <code>GET /api/products/detail?id=1</code>
        </a>
      </li>
      <li>
        <a href="${pageContext.request.contextPath}/api/user/me">
          <span>当前登录用户</span>
          <code>GET /api/user/me</code>
        </a>
      </li>
    </ul>
  </section>
</main>
</body>
</html>
