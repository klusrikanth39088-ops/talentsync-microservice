var token = localStorage.getItem('token');
if (!token) {
  window.location.href = '/login.html';
}

var uName = localStorage.getItem('displayName') || localStorage.getItem('email');
document.getElementById('uLabel').innerText = uName + ' (HR)';
document.getElementById('wTitle').innerText = 'Welcome, ' + uName + ' (HR / Recruiter)';

function hdr() {
  return { 'Content-Type': 'application/json', 'Authorization': 'Bearer ' + token };
}

function logout() {
  localStorage.clear();
  window.location.href = '/login.html';
}

function extractId(obj) {
  if (!obj) return null;
  if (obj.id !== undefined && obj.id !== null) return obj.id;
  if (obj.applicationId !== undefined && obj.applicationId !== null) return obj.applicationId;
  if (obj.jobId !== undefined && obj.jobId !== null) return obj.jobId;
  return null;
}

function formatAppCode(id) {
  var s = String(id);
  while (s.length < 4) { s = '0' + s; }
  return 'APP-' + s + ' (#' + id + ')';
}

function toggleMode() {
  var on = document.getElementById('iMode').value === 'ONLINE';
  document.getElementById('linkBox').style.display = on ? 'block' : 'none';
  document.getElementById('locBox').style.display = on ? 'none' : 'block';
}

function showSec(s) {
  var list = ['jobs', 'apps', 'sched', 'api'];
  for (var i = 0; i < list.length; i++) {
    document.getElementById('sec-' + list[i]).classList.toggle('hidden', list[i] !== s);
  }
  document.getElementById('bJobs').className = (s === 'jobs') ? 'btn' : 'btn btn-gray';
  document.getElementById('bApps').className = (s === 'apps') ? 'btn' : 'btn btn-gray';
  document.getElementById('bSched').className = (s === 'sched') ? 'btn' : 'btn btn-gray';
  document.getElementById('bApi').className = (s === 'api') ? 'btn' : 'btn btn-gray';
}

function scheduleForCandidate(appId) {
  document.getElementById('iApp').value = appId;
  document.getElementById('oApp').value = appId;
  showSec('sched');
  document.getElementById('iDate').focus();
}

function runApi() {
  var m = document.getElementById('sbM').value;
  var p = document.getElementById('sbP').value;
  var b = document.getElementById('sbB').value.trim();
  var opts = { method: m, headers: hdr() };
  if (m !== 'GET' && b) {
    opts.body = b;
  }

  document.getElementById('sbSt').innerText = 'SENDING...';
  fetch(p, opts).then(function(r) {
    document.getElementById('sbSt').innerText = 'HTTP ' + r.status;
    return r.text().then(function(t) {
      try { document.getElementById('sbR').innerText = JSON.stringify(JSON.parse(t), null, 2); }
      catch (e) { document.getElementById('sbR').innerText = t || '(Empty Response)'; }
      loadJobs();
      loadApps();
    });
  }, function() {
    document.getElementById('sbSt').innerText = 'ERROR';
    document.getElementById('sbR').innerText = 'Cannot reach API Gateway (:8080).';
  });
}

function addJob(e) {
  e.preventDefault();
  fetch('/api/jobs', {
    method: 'POST',
    headers: hdr(),
    body: JSON.stringify({
      title: document.getElementById('jTitle').value,
      department: document.getElementById('jDept').value,
      location: document.getElementById('jLoc').value,
      salaryRange: document.getElementById('jSal').value,
      startDate: document.getElementById('jStart').value,
      closingDate: document.getElementById('jClose').value
    })
  }).then(function(r) {
    if (r.ok) {
      e.target.reset();
      alert('Job published!');
      loadJobs();
    }
  });
}

function setSt(id, st) {
  fetch('/api/jobs/' + id + '/status?status=' + st, { method: 'PATCH', headers: hdr() })
    .then(function(r) { if (r.ok) { loadJobs(); } });
}

function loadJobs() {
  fetch('/api/jobs').then(function(r) { return r.ok ? r.json() : []; }).then(function(jobs) {
    if (!Array.isArray(jobs) || !jobs.length) {
      document.getElementById('jobsList').innerHTML = '<p style="color:#94a3b8;">No jobs posted.</p>';
      return;
    }
    var html = '';
    for (var i = 0; i < jobs.length; i++) {
      var j = jobs[i];
      var jId = extractId(j);
      var cls = (j.status === 'OPEN') ? 'open' : 'closed';
      var btn = (j.status === 'OPEN')
        ? '<button type="button" class="btn btn-amber" onclick="setSt(' + jId + ',\'CLOSED\')">Close</button>'
        : '<button type="button" class="btn btn-green" onclick="setSt(' + jId + ',\'OPEN\')">Reopen</button>';
      html += '<div class="item"><div class="row"><div><strong>Job #' + jId + ': ' + j.title + '</strong> <span class="badge ' + cls + '">' + j.status + '</span>' +
              '<div style="font-size:12px;color:#94a3b8;">' + j.department + ' | ' + j.location + ' | ' + j.salaryRange + '</div>' +
              '<div style="font-size:12px;color:#38bdf8;">Start: ' + (j.startDate || '-') + ' | Close: ' + (j.closingDate || '-') + '</div></div>' +
              '<div>' + btn + '</div></div></div>';
    }
    document.getElementById('jobsList').innerHTML = html;
  });
}

function renderAppList(apps) {
  if (!Array.isArray(apps) || !apps.length) {
    document.getElementById('appsList').innerHTML = '<p style="color:#94a3b8;">No applications yet.</p>';
    return;
  }

  var uniqueApps = [];
  var seen = {};
  for (var k = 0; k < apps.length; k++) {
    var idVal = extractId(apps[k]);
    if (idVal !== null && !seen[idVal]) {
      seen[idVal] = true;
      uniqueApps.push(apps[k]);
    }
  }

  var html = '';
  for (var i = 0; i < uniqueApps.length; i++) {
    var a = uniqueApps[i];
    var appId = extractId(a);
    var actionBtn = '';
    if (a.status === 'APPLIED') {
      actionBtn = '<button type="button" class="btn btn-amber" onclick="approve(' + appId + ')">HR Approve (Shortlist)</button>';
    } else if (a.status === 'SHORTLISTED') {
      actionBtn = '<button type="button" class="btn btn-green" onclick="scheduleForCandidate(' + appId + ')">Schedule Interview &rarr;</button>';
    } else {
      actionBtn = '<button type="button" class="btn" onclick="scheduleForCandidate(' + appId + ')">Update / Offer &rarr;</button>';
    }

    html += '<div class="item"><div class="row">' +
            '<div><strong style="color:#38bdf8;">' + formatAppCode(appId) + '</strong> &bull; Job #' + a.jobId + ' &bull; Candidate #' + a.candidateId + ' &bull; <a href="' + a.resumeUrl + '" target="_blank" style="color:#38bdf8;">Resume</a></div>' +
            '<div><span class="badge ' + (a.status !== 'APPLIED' ? 'open' : '') + '" style="margin-right:8px;">' + a.status + '</span>' + actionBtn + '</div>' +
            '</div></div>';
  }
  document.getElementById('appsList').innerHTML = html;
}

function loadApps() {
  fetch('/api/applications', { headers: hdr() }).then(function(r) {
    if (r.ok) {
      return r.json().then(function(allApps) { renderAppList(allApps); });
    }
    return fetch('/api/jobs', { headers: hdr() }).then(function(rj) { return rj.ok ? rj.json() : []; }).then(function(jobs) {
      return Promise.all(jobs.map(function(j) {
        var jId = extractId(j);
        return jId ? fetch('/api/applications/job/' + jId, { headers: hdr() }).then(function(ra) { return ra.ok ? ra.json() : []; }) : Promise.resolve([]);
      })).then(function(arr) { renderAppList([].concat.apply([], arr)); });
    });
  });
}

function approve(id) {
  fetch('/api/applications/' + id + '/status?status=SHORTLISTED', { method: 'PATCH', headers: hdr() })
    .then(function(r) {
      if (r.ok) {
        alert(formatAppCode(id) + ' Shortlisted! Click "Schedule Interview" to book the slot.');
        loadApps();
      }
    });
}

function schedInt(e) {
  e.preventDefault();
  var id = document.getElementById('iApp').value;
  var m = document.getElementById('iMode').value;
  fetch('/api/recruitment/schedule/' + id, {
    method: 'POST',
    headers: hdr(),
    body: JSON.stringify({
      interviewMode: m,
      interviewDate: document.getElementById('iDate').value,
      interviewTime: document.getElementById('iTime').value,
      meetingLink: (m === 'ONLINE') ? document.getElementById('iLink').value : '',
      interviewLocation: (m === 'OFFLINE') ? document.getElementById('iLoc').value : '',
      interviewerName: document.getElementById('iPanel').value
    })
  }).then(function(r) {
    if (r.ok) {
      e.target.reset();
      alert('Interview scheduled for ' + formatAppCode(id) + '!');
      loadApps();
    } else {
      alert('Approve application first.');
    }
  });
}

function sendOffer(e) {
  e.preventDefault();
  var id = document.getElementById('oApp').value;
  fetch('/api/recruitment/offer/' + id, {
    method: 'POST',
    headers: hdr(),
    body: JSON.stringify({ offerSalary: document.getElementById('oSal').value })
  }).then(function(r) {
    if (r.ok) {
      e.target.reset();
      alert('Offer released for ' + formatAppCode(id) + '!');
      loadApps();
    }
  });
}

loadJobs();
loadApps();
