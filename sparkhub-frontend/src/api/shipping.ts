import service from '@/utils/request'

export const shippingApi = <T>(url: string, data?: object) =>
  service({ url: `/shipping/${url}`, method: data ? 'PUT' : 'GET', data }) as unknown as Promise<T>
