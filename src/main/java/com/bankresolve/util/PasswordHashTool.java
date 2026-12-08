package com.bankresolve.util;
import org.mindrot.jbcrypt.BCrypt;
/** Prints a BCrypt hash: pass the password as the first argument. */
public class PasswordHashTool { public static void main(String[] a) { System.out.println(BCrypt.hashpw(a[0], BCrypt.gensalt(12))); } }
