<!DOCTYPE html>
<html lang="uk">
<head>
  <meta charset="UTF-8">
  <title>Chat</title>
  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-light">
<div class="container mt-4" style="max-width: 900px;">

  <div class="d-flex justify-content-between align-items-center mb-3">
    <h3 class="m-0">Chat (dialog #${dialogId})</h3>
    <div>
      <a class="btn btn-outline-secondary btn-sm" href="/liked">Back</a>
      <a class="btn btn-outline-danger btn-sm" href="/logout">Logout</a>
    </div>
  </div>

  <div class="card shadow-sm mb-3">
    <div class="card-body" style="max-height: 420px; overflow:auto;">
      <#if isEmpty?? && isEmpty == true>
        <div class="text-muted">No messages yet. Say hi 👋</div>
      <#else>
        <#list messages as m>
          <#assign u = m.user>
          <div class="mb-3">
            <div class="d-flex align-items-center gap-2">
              <img src="${u.photoUrl}" style="width: 36px; height:36px; border-radius: 50%; object-fit: cover;">
              <div>
                <div class="fw-semibold">${u.firstName} ${u.lastName} <span class="text-muted">(@${u.username})</span></div>
                <div class="text-muted small">${m.created_at?string["yyyy-MM-dd HH:mm:ss"]}</div>
              </div>
            </div>
            <div class="mt-2">${m.message}</div>
            <hr/>
          </div>
        </#list>
      </#if>
    </div>
  </div>

  <div class="card shadow-sm">
    <div class="card-body">
      <form method="post" action="/messages/${dialogId}" class="d-flex gap-2">
        <input class="form-control" name="message" placeholder="Type message..." required>
        <button class="btn btn-primary" type="submit">Send</button>
      </form>
    </div>
  </div>

</div>
</body>
</html>