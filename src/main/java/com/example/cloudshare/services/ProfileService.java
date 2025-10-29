    package com.example.cloudshare.services;

    import com.example.cloudshare.documents.ProfileDocument;
    import com.example.cloudshare.dto.ProfileDTO;
    import com.example.cloudshare.repository.ProfileRepository;
    import lombok.RequiredArgsConstructor;

    import org.springframework.security.core.context.SecurityContextHolder;
    import org.springframework.security.core.userdetails.UsernameNotFoundException;
    import org.springframework.stereotype.Service;

    import java.time.Instant;

    @Service
    @RequiredArgsConstructor
    public class ProfileService {

        private final  ProfileRepository profileRepository;
        public ProfileDTO createProfile(ProfileDTO profileDTO){

              if(profileRepository.existsByClerkId(profileDTO.getClerkId())){
                  return   updateProfile(profileDTO);
              }
               ProfileDocument profile=ProfileDocument.builder().clerkId(profileDTO.getClerkId()).email(profileDTO.getEmail()).firstName(profileDTO.getFirstName()).lastName(profileDTO.getLastName()).credits(profileDTO.getCredits()).createdAt(Instant.now()).build();
               profile=profileRepository.save(profile);
               return ProfileDTO.builder().clerkId(profile.getClerkId()).email(profile.getEmail()).firstName(profile.getFirstName()).credits(5).createdAt(Instant.now()).id(profile.getId()).build();

        }

        public ProfileDTO updateProfile(ProfileDTO profileDTO){

           ProfileDocument extistingProfile= profileRepository.findByClerkId(profileDTO.getClerkId());
           if(extistingProfile != null){
               if(profileDTO.getEmail() != null && !profileDTO.getEmail().isEmpty()){
                      extistingProfile.setEmail(profileDTO.getEmail());
               }
               if(profileDTO.getFirstName() != null  && !profileDTO.getFirstName().isEmpty()){
                    extistingProfile.setFirstName(profileDTO.getFirstName());
               }
               if(profileDTO.getLastName() != null  && !profileDTO.getLastName().isEmpty()){
                   extistingProfile.setLastName(profileDTO.getLastName());
               }
               if(profileDTO.getPhotoUrl() != null  && !profileDTO.getPhotoUrl().isEmpty()){
                   extistingProfile.setPhotoUrl(profileDTO.getPhotoUrl());
               }
               profileRepository.save(extistingProfile);
             return   ProfileDTO.builder().id(extistingProfile.getId()).email(extistingProfile.getEmail()).clerkId(extistingProfile.getClerkId()).firstName(extistingProfile.getFirstName()).lastName(extistingProfile.getLastName()).credits(extistingProfile.getCredits()).createdAt(extistingProfile.getCreatedAt()).photoUrl(extistingProfile.getPhotoUrl()).build();
           }
           return null;
        }


        public boolean existByClerkId(String ClerkId){
            return profileRepository.existsByClerkId(ClerkId);
        }

        public void deleteProfile(String clerkId){
            ProfileDocument existingprofile=profileRepository.findByClerkId(clerkId);
            if(existingprofile != null){
                profileRepository.delete(existingprofile);
            }
        }

      public ProfileDocument  getCurrentProfile(){
            if(SecurityContextHolder.getContext().getAuthentication() == null){
                throw new UsernameNotFoundException("User not authenticated");
            }

            String clerkId=SecurityContextHolder.getContext().getAuthentication().getName();
          return profileRepository.findByClerkId(clerkId);
        }






    }
