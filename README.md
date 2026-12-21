# BuildTrack Backend

REST API backend for **BuildTrack**, a project management application. The backend provides user authentication, project management, project image management, and role-based access control.

## Tech Stack

- Java
- Spring Boot
- Maven
- MySQL
- Spring Security
- Cloudinary – Project image storage
- Thumbnailator – Image compression

## Core Features

### Authentication and User Management

- Session-based authentication using `JSESSIONID` cookies.
- User registration and login.
- Retrieve the currently authenticated user.
- Update user profile.
- Change password with current-password validation.
- Logout by invalidating the session.
- Password hashing using BCrypt.

> Authentication is session-based; the current implementation does not use JWT.

### User Roles

The application includes three user roles:

- `ADMIN`
- `PROJECT_MANAGER`
- `TEAM_MEMBER`

Role-based permissions control access to protected operations.

### Project Management

- Create and retrieve projects.
- Manage project information through the Projects API.
- Support project creation with or without images.
- Apply project-level permissions.

### Project Image Management

- Upload multiple project images using Cloudinary.
- Compress images before uploading.
- Automatically assign the first uploaded image as the cover image.
- Automatically promote another image when the current cover is deleted.
- Store image metadata, including Cloudinary URL and public ID.
- Allow image deletion by the uploader or an authorized project manager.
- Clean up uploaded Cloudinary images if saving their database records fails.

## Cloudinary Integration

Project images are stored using Cloudinary.

Configure the following environment variables:

```properties
CLOUDINARY_CLOUD_NAME=your_cloud_name
CLOUDINARY_API_KEY=your_api_key
CLOUDINARY_API_SECRET=your_api_secret