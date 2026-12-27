
pipeline {
    agent any

    triggers {
        pollSCM('H/2 * * * *')
    }

    environment {
        IMAGE_NAME = 'khaledharb/spring-boot-app'
        EC2_HOST = '13.51.56.40'
        APP_PORT = '8081'

        DOCKER_EXE = 'C:\\Users\\Hemaya-IT\\AppData\\Local\\Programs\\DockerDesktop\\resources\\bin\\docker.exe'
    }

    stages {

        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Build JAR') {
            steps {
                bat 'mvn clean package -DskipTests'
            }
        }

        stage('Test Docker') {
            steps {
                bat '''
                    "%DOCKER_EXE%" version
                    if errorlevel 1 exit /b 1
                '''
            }
        }

        stage('Build Docker Image') {
            steps {
                bat '''
                    "%DOCKER_EXE%" build -t %IMAGE_NAME%:%BUILD_NUMBER% .
                    if errorlevel 1 exit /b 1

                    "%DOCKER_EXE%" tag %IMAGE_NAME%:%BUILD_NUMBER% %IMAGE_NAME%:latest
                    if errorlevel 1 exit /b 1
                '''
            }
        }

        stage('Push to Docker Hub') {
            steps {
                withCredentials([
                    usernamePassword(
                        credentialsId: 'dockerhub-credentials',
                        usernameVariable: 'DOCKER_USER',
                        passwordVariable: 'DOCKER_TOKEN'
                    )
                ]) {
                    bat '''
                        @echo off

                        powershell.exe -NoProfile -NonInteractive -Command "$env:DOCKER_TOKEN | & $env:DOCKER_EXE login --username $env:DOCKER_USER --password-stdin; if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }"

                        if errorlevel 1 exit /b 1

                        "%DOCKER_EXE%" push %IMAGE_NAME%:%BUILD_NUMBER%
                        if errorlevel 1 exit /b 1

                        "%DOCKER_EXE%" push %IMAGE_NAME%:latest
                        if errorlevel 1 exit /b 1

                        "%DOCKER_EXE%" logout
                    '''
                }
            }
        }

        stage('Deploy to EC2') {
            steps {
                withCredentials([
                    sshUserPrivateKey(
                        credentialsId: 'ec2-ssh-key',
                        keyFileVariable: 'SSH_KEY',
                        usernameVariable: 'SSH_USER'
                    )
                ]) {
                    powershell '''
                        $key = $env:SSH_KEY

                        # Configure private key permissions
                        $acl = New-Object System.Security.AccessControl.FileSecurity
                        $acl.SetAccessRuleProtection($true, $false)

                        $system = New-Object System.Security.Principal.NTAccount("SYSTEM")
                        $admins = New-Object System.Security.Principal.NTAccount("BUILTIN", "Administrators")

                        $read = [System.Security.AccessControl.FileSystemRights]::Read
                        $allow = [System.Security.AccessControl.AccessControlType]::Allow
                        $inherit = [System.Security.AccessControl.InheritanceFlags]::None
                        $prop = [System.Security.AccessControl.PropagationFlags]::None

                        $acl.SetOwner($admins)

                        $acl.AddAccessRule(
                            (New-Object System.Security.AccessControl.FileSystemAccessRule(
                                $system, $read, $inherit, $prop, $allow
                            ))
                        )

                        $acl.AddAccessRule(
                            (New-Object System.Security.AccessControl.FileSystemAccessRule(
                                $admins, $read, $inherit, $prop, $allow
                            ))
                        )

                        Set-Acl -Path $key -AclObject $acl

                        # Build remote deployment command
                        $remoteCommand = "docker pull $env:IMAGE_NAME`:$env:BUILD_NUMBER && (docker rm -f spring-boot-app || true) && docker run -d --restart unless-stopped -p $env:APP_PORT`:8081 --name spring-boot-app $env:IMAGE_NAME`:$env:BUILD_NUMBER"

                        # Connect and deploy
                        & ssh.exe -i $key -o StrictHostKeyChecking=no "$env:SSH_USER@$env:EC2_HOST" $remoteCommand

                        if ($LASTEXITCODE -ne 0) {
                            throw "EC2 deployment failed with exit code $LASTEXITCODE"
                        }
                    '''
                }
            }
        }
    }

    post {
        success {
            echo 'Application deployed successfully!'
        }

        failure {
            echo 'Pipeline failed. Check Console Output.'
        }
    }
}
