package com.beryltune.optimizer;

interface IShellService {
    /**
     * Executes a single command inside the Shizuku privileged shell process (uid 2000).
     * Returns a formatted string: "EXIT:<code\nSTDOUT:\n...\nSTDERR:\n...".
     */
    String exec(String command, long timeoutMillis) = 1;

    /**
     * Cleanly terminates the UserService process when Shizuku disconnects or app exits.
     */
    void destroy() = 16777114;
}
