<!DOCTYPE html>
<html lang="uk">
<head>
  <meta charset="UTF-8">
  <title>Matches</title>
  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-light">
<div class="container mt-4" style="max-width: 820px;">
  <div class="d-flex justify-content-between align-items-center mb-3">
    <h3 class="m-0">Matches</h3>
    <div>
      <a class="btn btn-outline-primary btn-sm" href="/users">Back</a>
      <a class="btn btn-outline-danger btn-sm" href="/logout">Logout</a>
    </div>
  </div>

  <#if isEmpty?? && isEmpty == true>
    <div class="alert alert-info">No matches yet. Like someone who likes you back 🙂</div>
  <#else>
    <div class="row g-3">
      <#list liked as row>
        <#assign u = row.user>
        <div class="col-md-6">
          <div class="card shadow-sm h-100">
            <img src="${u.photoUrl}" class="card-img-top" style="height: 260px; object-fit: cover;">
            <div class="card-body">
              <h5 class="card-title">${u.firstName} ${u.lastName}</h5>
              <a class="btn btn-primary w-100" href="/messages/${row.dialogId}">Open chat</a>
            </div>
          </div>
        </div>
      </#list>
    </div>
  </#if>

</div>
</body>
</html>