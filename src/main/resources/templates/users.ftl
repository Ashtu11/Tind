<!DOCTYPE html>
<html lang="uk">
<head>
  <meta charset="UTF-8">
  <title>Profiles</title>
  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-light">
<div class="container mt-4" style="max-width: 720px;">

  <div class="d-flex justify-content-between align-items-center mb-3">
    <h3 class="m-0">Profiles</h3>
    <div>
      <a class="btn btn-outline-secondary btn-sm" href="/liked">Matches</a>
      <a class="btn btn-outline-danger btn-sm" href="/logout">Logout</a>
    </div>
  </div>

  <#if noProfiles?? && noProfiles == true>
    <div class="alert alert-info">No profiles available.</div>
  <#else>
    <div class="card shadow-sm">
      <div class="card-body">
        <h4 class="mb-2">${profile.firstName} ${profile.lastName}</h4>
        <img src="${profile.photoUrl}" class="img-fluid rounded mb-3" style="max-height: 420px; object-fit: cover; width: 100%;">

        <form method="post" action="/users" class="d-flex gap-2">
          <button class="btn btn-success w-50" name="choice" value="true" type="submit">Yes</button>
          <button class="btn btn-danger w-50"  name="choice" value="false" type="submit">No</button>
        </form>
      </div>
    </div>
  </#if>

</div>
</body>
</html>