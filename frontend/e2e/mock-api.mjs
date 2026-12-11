// TEST FIXTURE ONLY: a throwaway API used to render the real frontend in a
// browser for responsive checks. It is not part of the application.
import http from "node:http";

const user = { id: 1, email: "admin@acme.test", firstName: "Asha", lastName: "Rao", username: "asha", emailVerified: true, platformRole: "USER" };
const orgs = [{ organizationId: 1, organizationName: "Acme Robotics Private Limited", organizationSlug: "acme", role: "ORG_ADMIN" }];
const auth = { accessToken: "test-token", user, organizations: orgs };
const now = "2026-11-20T10:00:00";
const longName = "Priya Venkatasubramanian-Narayanan";
const members = [
  { userId: 1, firstName: "Asha", lastName: "Rao", email: "admin@acme.test", role: "ORG_ADMIN", status: "ACTIVE", joinedAt: now },
  { userId: 2, firstName: "Priya", lastName: "Venkatasubramanian-Narayanan", email: "priya.venkatasubramanian-narayanan@acme-robotics.example.com", role: "MANAGER", status: "ACTIVE", joinedAt: now },
  { userId: 3, firstName: "Arjun", lastName: null, email: "arjun@acme.test", role: "MEMBER", status: "ACTIVE", joinedAt: now },
];
const projects = [1, 2, 3].map((i) => ({
  id: i, organizationId: 1, name: i === 1 ? "Customer onboarding platform rewrite for enterprise accounts" : `Project ${i}`,
  description: "A fairly long project description that should truncate gracefully on narrow screens without breaking the layout.",
  status: ["ACTIVE", "PLANNING", "COMPLETED"][i - 1], createdBy: 1, startDate: "2026-11-01", dueDate: "2026-12-31", createdAt: now, updatedAt: now,
}));
const task = (id, over = {}) => ({
  id, projectId: 1, organizationId: 1, createdBy: 1, assignedToUserId: id % 2 ? 2 : null,
  title: id === 1 ? "Investigate intermittent timeout when synchronising very large organisation member lists" : `Task number ${id}`,
  description: "Details", status: ["TODO", "IN_PROGRESS", "IN_REVIEW", "DONE", "CANCELLED"][id % 5], priority: ["LOW", "MEDIUM", "HIGH", "URGENT"][id % 4],
  dueDate: "2026-12-05", version: 1, createdAt: now, updatedAt: now, ...over,
});
const tasks = [1, 2, 3, 4, 5].map((i) => task(i));
const page = (content) => ({ content, page: 0, size: 20, totalElements: content.length, totalPages: 1 });
const profile = { profileId: 1, organizationMemberId: 1, userId: 2, firstName: "Priya", lastName: "Venkatasubramanian-Narayanan", username: "priya", email: members[1].email, organizationRole: "MANAGER", designation: "Senior Engineer", department: "Platform", totalExperienceMonths: 60, employmentStartDate: "2022-01-10", skills: ["Java", "Spring", "React", "MySQL"] };
const teams = [{ id: 1, organizationId: 1, createdBy: 1, name: "Backend Platform Engineering", key: "BACKEND", description: "Owns services", status: "ACTIVE", createdAt: now, updatedAt: now }];

const routes = [
  ["POST", /^\/api\/auth\/refresh$/, () => auth],
  ["POST", /^\/api\/auth\/organizations\/\d+\/select$/, () => auth],
  ["GET", /^\/api\/csrf$/, () => ({ headerName: "X-XSRF-TOKEN", token: "csrf" })],
  ["GET", /^\/api\/organizations$/, () => [{ id: 1, name: orgs[0].organizationName, slug: "acme", status: "ACTIVE", primaryLocationId: 1, primaryLocationName: "HQ", city: "Hyderabad", state: "TS", country: "India", postalCode: "500001", role: "ORG_ADMIN" }]],
  ["GET", /^\/api\/organizations\/1$/, () => ({ id: 1, name: orgs[0].organizationName, slug: "acme", status: "ACTIVE", primaryLocationId: 1, primaryLocationName: "HQ", city: "Hyderabad", state: "TS", country: "India", postalCode: "500001", role: "ORG_ADMIN" })],
  ["GET", /^\/api\/organizations\/1\/members$/, () => members],
  ["GET", /^\/api\/organizations\/1\/invitations$/, () => [{ id: 1, organizationId: 1, organizationName: "Acme", email: "new.hire.with.a.really.long.email.address@example.com", role: "MEMBER", status: "PENDING", expiresAt: "2026-12-01T00:00:00", acceptedAt: null }]],
  ["GET", /^\/api\/invitations\/abc$/, () => ({ organizationName: "Acme Robotics", email: "me@example.com", role: "MEMBER", expired: false })],
  ["GET", /^\/api\/projects$/, () => projects],
  ["GET", /^\/api\/projects\/\d+$/, (u) => projects[Number(u.split("/")[3]) - 1] ?? projects[0]],
  ["GET", /^\/api\/projects\/\d+\/tasks\/page$/, () => page(tasks)],
  ["GET", /^\/api\/projects\/\d+\/tasks\/\d+$/, (u) => task(Number(u.split("/")[5]))],
  ["GET", /^\/api\/projects\/\d+\/tasks\/\d+\/comments$/, () => page([{ id: 1, taskId: 1, userId: 2, authorName: longName, content: "Looks good to me, but please check the unusually_long_unbroken_token_that_could_overflow_the_comment_container_on_small_screens_1234567890.", createdAt: now, updatedAt: "2026-11-20T11:00:00" }])],
  ["GET", /^\/api\/projects\/\d+\/members$/, () => [{ projectMemberId: 1, projectId: 1, userId: 2, username: "priya", firstName: "Priya", lastName: "Venkatasubramanian-Narayanan", email: members[1].email, joinedAt: now }]],
  ["GET", /^\/api\/projects\/\d+\/teams$/, () => [{ projectTeamId: 1, projectId: 1, teamId: 1, teamName: teams[0].name, teamKey: "BACKEND", joinedAt: now }]],
  ["GET", /^\/api\/teams$/, () => teams],
  ["GET", /^\/api\/teams\/1$/, () => teams[0]],
  ["GET", /^\/api\/teams\/1\/members$/, () => [{ teamMemberId: 1, teamId: 1, userId: 2, firstName: "Priya", lastName: "Venkatasubramanian-Narayanan", email: members[1].email, status: "ACTIVE", joinedAt: now }]],
  ["GET", /^\/api\/tasks\/mine$/, () => page(tasks.slice(0, 3))],
  ["GET", /^\/api\/notifications$/, () => page([{ id: 1, type: "TASK_ASSIGNED", title: "Task assigned to you", message: "\"Investigate intermittent timeout when synchronising very large organisation member lists\" was assigned to you.", read: false, createdAt: now }, { id: 2, type: "TASK_COMMENTED", title: "New comment", message: "Priya commented.", read: true, createdAt: now }])],
  ["GET", /^\/api\/notifications\/unread-count$/, () => ({ count: 3 })],
  ["GET", /^\/api\/employees\/me\/profile$/, () => ({ ...profile, userId: 1, firstName: "Asha", lastName: "Rao", organizationRole: "ORG_ADMIN" })],
  ["GET", /^\/api\/employees\/\d+$/, () => profile],
];

http.createServer((req, res) => {
  const origin = req.headers.origin ?? "http://localhost:3000";
  res.setHeader("Access-Control-Allow-Origin", origin);
  res.setHeader("Access-Control-Allow-Credentials", "true");
  res.setHeader("Access-Control-Allow-Headers", "authorization,content-type,x-xsrf-token");
  res.setHeader("Access-Control-Allow-Methods", "GET,POST,PUT,PATCH,DELETE,OPTIONS");
  if (req.method === "OPTIONS") { res.writeHead(204); return res.end(); }
  const url = req.url.split("?")[0];
  const hit = routes.find(([m, re]) => m === req.method && re.test(url));
  if (!hit) { res.writeHead(404, { "content-type": "application/json" }); return res.end(JSON.stringify({ success: false, code: "ROUTE_NOT_FOUND", message: "not mocked", fieldErrors: null })); }
  res.writeHead(200, { "content-type": "application/json" });
  res.end(JSON.stringify(hit[2](url)));
}).listen(8080, () => console.log("mock api on 8080"));
