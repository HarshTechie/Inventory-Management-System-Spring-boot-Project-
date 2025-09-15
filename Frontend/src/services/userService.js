import { authAPI } from './api';

export const getUsers = async () => {
  try {
    return await authAPI.getAllUsers();
  } catch (error) {
    console.error('Error fetching users:', error);
    throw error;
  }
};

export const getUserById = async (id) => {
  try {
    return await authAPI.getUserById(id);
  } catch (error) {
    console.error('Error fetching user:', error);
    throw error;
  }
};

export const updateUser = async (id, user) => {
  try {
    return await authAPI.updateUser(id, user);
  } catch (error) {
    console.error('Error updating user:', error);
    throw error;
  }
};

export const deleteUser = async (id) => {
  try {
    await authAPI.deleteUser(id);
  } catch (error) {
    console.error('Error deleting user:', error);
    throw error;
  }
};


