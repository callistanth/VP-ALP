import { Subject, SubjectMember, User } from '@prisma/client';

// Bentuk JSON ini harus sama dengan SubjectDto di Android (data/remote/Dto.kt)
export interface SubjectResponse {
  id: number;
  name: string;
  color: string;
  role: string; // peran akun yang sedang login: "owner" | "editor" | "viewer"
  memberCount: number;
  inviteCode: string | null; // hanya dikirim ke pemilik
  shareRole: string; // akses teman yang gabung pakai kode
}

export type SubjectWithMembers = Subject & { members: SubjectMember[] };

export function toSubjectResponse(subject: SubjectWithMembers, userId: number): SubjectResponse {
  const role = subject.members.find(function isMe(member) {
    return member.userId === userId;
  })?.role ?? 'viewer';
  return {
    id: subject.id,
    name: subject.name,
    color: subject.color,
    role,
    memberCount: subject.members.length,
    inviteCode: role === 'owner' ? subject.inviteCode : null,
    shareRole: subject.shareRole,
  };
}

export interface MemberResponse {
  userId: number;
  name: string;
  role: string;
}

export function toMemberResponse(member: SubjectMember & { user: User }): MemberResponse {
  return { userId: member.userId, name: member.user.name, role: member.role };
}
