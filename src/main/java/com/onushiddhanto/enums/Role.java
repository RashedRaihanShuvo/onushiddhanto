package com.onushiddhanto.enums;

/**
 * Platform user roles used for Role-Based Access Control (RBAC).
 *
 * <ul>
 *   <li>{@link #ADMIN} — manages contests, problems, users and system monitoring.</li>
 *   <li>{@link #PROBLEM_SETTER} — adds curriculum-friendly Bangla problems and solutions.</li>
 *   <li>{@link #STUDENT} — solves problems, joins contests, tracks rating.</li>
 * </ul>
 *
 * <p>Spring Security authorities are derived as {@code "ROLE_" + name()}.</p>
 */
public enum Role {
    ADMIN,
    PROBLEM_SETTER,
    STUDENT
}
